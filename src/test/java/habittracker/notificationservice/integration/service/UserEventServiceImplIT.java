package habittracker.notificationservice.integration.service;

import habittracker.notificationservice.NotificationServiceApplication;
import habittracker.notificationservice.dto.UserDTO;
import habittracker.notificationservice.dto.UserEventDTO;
import habittracker.notificationservice.feignclient.UserServiceClient;
import habittracker.notificationservice.model.UserEventEntity;
import habittracker.notificationservice.repository.UserEventMongoRepository;
import habittracker.notificationservice.service.TelegramNotificationService;
import habittracker.notificationservice.service.UserEventService;
import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.File;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest(classes = NotificationServiceApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
class UserEventServiceImplIT {

    @Container
    static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:4.4.4")
            .withExposedPorts(27017)
            .waitingFor(Wait.forListeningPort().withStartupTimeout(Duration.ofSeconds(60)));

    @MockBean
    private TelegramNotificationService notificationService;

    @MockBean
    private UserServiceClient userServiceClient;

    @Autowired
    private UserEventMongoRepository userEventMongoRepository;

    @Autowired
    private UserEventService userEventService;

    private UserEventDTO userEventDTO;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", mongoDBContainer::getReplicaSetUrl);
    }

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
    void setUp() {
        userEventMongoRepository.deleteAll();

        userEventDTO = new UserEventDTO(
                null, // id будет генерироваться
                "USER_CREATED",
                "testUser",
                "Welcome!",
                List.of("recipient1", "recipient2"),
                "1234567890",
                "testuser@example.com",
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        UserDTO userDTO = new UserDTO(
                1L,
                "testUser",
                "1234567890",
                "testuser@example.com",
                Set.of());

        when(userServiceClient.findUserByUsername("testUser")).thenReturn(userDTO);
    }

    @Test
    @DisplayName("Saving entity in DB")
    void testSave() throws TelegramApiException {
        doNothing().when(notificationService).sendUserCreatedNotification(userEventDTO);

        UserEventDTO result = userEventService.save(userEventDTO);

        assertThat(result)
                .isNotNull()
                .extracting(UserEventDTO::id, UserEventDTO::username)
                .containsExactly(result.id(), userEventDTO.username());
    }

    @Test
    @DisplayName("Looking for all entities from DB")
    void testFindAll() {
        userEventMongoRepository.save(userEventDTO.toUserEventEntity());

        List<UserEventDTO> result = userEventService.findAll();

        assertThat(result)
                .isNotNull()
                .isNotEmpty() // Проверка на пустоту списка
                .hasSize(1)
                .first()
                .extracting(UserEventDTO::id, UserEventDTO::username)
                .containsExactly(result.get(0).id(), userEventDTO.username());
    }

    @Test
    @DisplayName("Looking for entity with given id")
    void testFindOne() {
        UserEventEntity savedUserEventEntity = userEventMongoRepository.save(userEventDTO.toUserEventEntity());

        UserEventDTO result = userEventService.findOne(savedUserEventEntity.getId().toHexString());

        assertThat(result)
                .isNotNull()
                .extracting(UserEventDTO::id, UserEventDTO::username)
                .containsExactly(savedUserEventEntity.getId().toHexString(), userEventDTO.username());
    }

    @Test
    @DisplayName("Deleting all entities from DB -> void DB")
    void testDeleteAll() {
        userEventMongoRepository.save(userEventDTO.toUserEventEntity());

        long countBefore = userEventMongoRepository.count();
        long deletedCount = userEventService.deleteAll();
        long countAfter = userEventMongoRepository.count();

        assertThat(countBefore).isEqualTo(deletedCount).isEqualTo(1L);
        assertThat(countAfter).isZero();
    }
}