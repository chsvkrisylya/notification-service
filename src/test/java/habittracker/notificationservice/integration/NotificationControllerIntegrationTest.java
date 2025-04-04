package habittracker.notificationservice.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import habittracker.notificationservice.NotificationServiceApplication;
import habittracker.notificationservice.dto.UserEventDTO;
import habittracker.notificationservice.service.MailNotificationService;
import habittracker.notificationservice.service.TelegramNotificationService;
import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = NotificationServiceApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class NotificationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MailNotificationService mailNotificationService;

    @MockBean
    private TelegramNotificationService telegramNotificationService;

    @Autowired
    private ObjectMapper objectMapper;

    static UserEventDTO event;

    @BeforeAll
    static void loadEnv() {
        String dotenvPath = new File(System.getProperty("user.dir")).getParent();
        Dotenv dotenv = Dotenv.configure()
                .directory(dotenvPath)
                .filename(".env.dev")
                .load();

        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));

        event = new UserEventDTO(
                "1",
                "eventType",
                "username",
                "message",
                List.of("1", "2"),
                "phoneNumber",
                "email",
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }

    @Test
    void sendUserCreatedNotificationSuccess() throws Exception {
        mockMvc.perform(post("/notifications/users/created")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(event)))
                .andExpect(status().isOk())
                .andExpect(content().string("Уведомление успешно отправлено."));

        verify(mailNotificationService).sendUserCreatedNotification(event);
        verify(telegramNotificationService).sendUserCreatedNotification(event);
    }

    @Test
    void getUserByUsernameReturnsUser() throws Exception {
        String username = "testUser";
        mockMvc.perform(get("/notifications/users/username/{username}", username))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10L))
                .andExpect(jsonPath("$.username").value(username))
                .andExpect(jsonPath("$.email").value("test@test.com"))
                .andExpect(jsonPath("$.roles[*].name").value(containsInAnyOrder("ADMIN", "USER")));
    }
}


