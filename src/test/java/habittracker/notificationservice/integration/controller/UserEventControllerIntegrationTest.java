package habittracker.notificationservice.integration.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import habittracker.notificationservice.NotificationServiceApplication;
import habittracker.notificationservice.dto.RoleDTO;
import habittracker.notificationservice.dto.UserDTO;
import habittracker.notificationservice.dto.UserEventDTO;
import habittracker.notificationservice.feignclient.UserServiceClient;
import habittracker.notificationservice.model.UserEventEntity;
import habittracker.notificationservice.repository.UserEventMongoRepository;
import habittracker.notificationservice.service.MailNotificationService;
import habittracker.notificationservice.service.TelegramNotificationService;
import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.File;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@Testcontainers
@SpringBootTest(classes = NotificationServiceApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
@AutoConfigureMockMvc
class UserEventControllerIntegrationTest {

    private List<UserEventDTO> userEventDTOList;

    private List<UserDTO> userDTOList;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserEventMongoRepository userEventMongoRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserServiceClient userServiceClient;

    @MockBean
    private  MailNotificationService mailNotificationService;

    @MockBean
    private TelegramNotificationService telegramNotificationService;

    @Container
    private static final  MongoDBContainer MONGO_DB_CONTAINER = new MongoDBContainer("mongo:latest");

    @BeforeAll
    static void loadEnv() {
        String dotenvPath = new File(System.getProperty("user.dir")).getParent();

        Dotenv dotenv = Dotenv.configure()
                .directory(dotenvPath)
                .filename(".env.local")
                .load();

        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
    }

    @BeforeEach
    public void setup() {
        userDTOList = List.of(
                new UserDTO(1L, "Test username", "Test phone number", "test@mail.com",
                        new HashSet<RoleDTO>()),
                new UserDTO(2L, "Test username 2", "Test phone number 2",
                        "test2@mail.com", new HashSet<RoleDTO>())
        );

        UserEventDTO userEventDTO1 = new UserEventDTO(
                "000000000000000000000001",
                "Test event type",
                "Test username",
                "Test message",
                List.of("2", "3", "4"),
                "Test phone number",
                "test@mail.com",
                LocalDateTime.of(2010, 10, 10, 10, 10),
                LocalDateTime.of(2011, 11, 11, 11, 11)
        );

        UserEventDTO userEventDTO2 = new UserEventDTO("000000000000000000000002",
                "Test event type 2",
                "Test username 2",
                "Test message 2",
                List.of("1", "3", "4"),
                "Test phone number 2",
                "test2@mail.com",
                LocalDateTime.of(2011, 11, 11, 11, 11),
                LocalDateTime.of(2011, 11, 11, 11, 11)
        );

        userEventDTOList = List.of(userEventDTO1, userEventDTO2);

        userEventMongoRepository.deleteAll();
        userEventMongoRepository.save(userEventDTO1.toUserEventEntity());
        userEventMongoRepository.save(userEventDTO2.toUserEventEntity());
    }

    @Test
    void createUserEventTest() throws Exception {
        UserEventDTO userEventDTO = new UserEventDTO("000000000000000000000003",
                "Test event type 3",
                "Test username 3",
                "Test message 3",
                List.of("1", "3", "4"),
                "Test phone number 3",
                "test3@mail.com",
                LocalDateTime.of(2012, 12, 12, 12, 12),
                LocalDateTime.of(2012, 12, 12, 12, 12)
        );
        UserDTO userDTO = new UserDTO(3L, "Test username 3", "Test phone number 3",
                "test3@mail.com", new HashSet<RoleDTO>());
        String userEventDTOJson = objectMapper.writeValueAsString(userEventDTO);

        when(userServiceClient.findUserByUsername(any())).thenReturn(userDTO);
        doNothing().when(mailNotificationService).sendUserCreatedNotification(any());
        doNothing().when(telegramNotificationService).sendUserCreatedNotification(any());

        mockMvc.perform(post("/api/userEvent")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userEventDTOJson))
                .andExpect(status().isCreated())
                .andExpect(content().json(userEventDTOJson));

        UserEventEntity expectedUserEventEntity = userEventDTO.toUserEventEntity();
        UserEventEntity actualUserEventEntity = userEventMongoRepository.
                findById(expectedUserEventEntity.getId()).orElse(null);

        assertThat(expectedUserEventEntity).isEqualTo(actualUserEventEntity);
    }

    @Test
    void findAllUserEventsTest() throws Exception {
        String expectJson = objectMapper.writeValueAsString(userEventDTOList);

        int i = 0;
        for (UserEventDTO userEventDTO : userEventDTOList) {
            when(userServiceClient.findUserByUsername(userEventDTO.username())).thenReturn(userDTOList.get(i));
            i++;
        }

        mockMvc.perform(get("/api/userEvents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2))
                .andExpect(content().json(expectJson));
    }

    @Test
    void findUserEventByIdTest() throws Exception {
        int i = 0;
        for (UserEventDTO userEventDTO : userEventDTOList) {

            String findByIdUrl = "/api/userEvent/00000000000000000000000" + (i + 1);
            when(userServiceClient.findUserByUsername(userEventDTO.username())).thenReturn(userDTOList.get(i));

            mockMvc.perform(get(findByIdUrl))
                    .andExpect(status().isOk())
                    .andExpect(content().json(objectMapper.writeValueAsString(userEventDTOList.get(i))));
            i++;
        }
    }

    @Test
    void deleteUserEventsTest() throws Exception {
        mockMvc.perform(delete("/api/userEvents"))
                .andExpect(status().isOk())
                .andExpect(content().json("2"));

        assertThat(userEventMongoRepository.findAll()).isEmpty();
    }

    @Test
    void handleNotFoundExceptionsTest() throws Exception {
        String nonExistentId = "000000000000000000000099";

        mockMvc.perform(get("/api/userEvent/{id}", nonExistentId))
                .andExpect(status().isNotFound())
                .andExpect(content().string("User event not found"));
    }

    @Test
    void handleAllExceptionsTest() throws Exception {
        when(userServiceClient.findUserByUsername(any())).thenThrow(new RuntimeException("Test Exception!"));

        mockMvc.perform(get("/api/userEvent/000000000000000000000001"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("Internal server error"));
    }

    @Test
    void sendUserCreatedNotificationTest() throws Exception {
        doNothing().when(mailNotificationService).sendUserCreatedNotification(any());

        mockMvc.perform(get("/api/userEvent/send-notification"))
                .andExpect(status().isOk());
    }
}
