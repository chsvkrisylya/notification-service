package habittracker.notificationservice.integration;

import habittracker.notificationservice.NotificationServiceApplication;
import habittracker.notificationservice.model.UserEventEntity;
import habittracker.notificationservice.repository.UserEventMongoRepository;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ContextConfiguration(classes = NotificationServiceApplication.class)
@Testcontainers
@DataMongoTest
@ActiveProfiles("local")
class MongoIntegrationTest {

    @Container
    static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:4.4.6")
            .withExposedPorts(27017)
            .waitingFor(Wait.forListeningPort().withStartupTimeout(Duration.ofSeconds(60)));

    @Autowired
    private UserEventMongoRepository userEventRepository;

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", mongoDBContainer::getReplicaSetUrl);
    }

    @BeforeEach
    void setUp() {
        userEventRepository.deleteAll();
    }

    @Test
    void createUserEvent() {
        ObjectId id = new ObjectId();
        UserEventEntity event = UserEventEntity.builder()
                .id(id)
                .username("testUser ")
                .eventType("testEvent")
                .message("This is a test message.")
                .createdAt(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .updatedAt(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .build();

        userEventRepository.save(event);

        long count = userEventRepository.count();
        assertThat(count).isEqualTo(1); // AssertJ

        UserEventEntity savedEvent = userEventRepository.findById(id).orElse(null);

        assertThat(savedEvent).isNotNull();
        assertThat(savedEvent.getUsername()).isEqualTo("testUser ");
        assertThat(savedEvent.getEventType()).isEqualTo("testEvent");
        assertThat(savedEvent.getMessage()).isEqualTo("This is a test message.");

        // Логи контейнера MongoDB для диагностики
        // System.out.println(mongoDBContainer.getLogs());
    }

    @Test
    void updateUserEvent() {
        ObjectId id = new ObjectId();

        UserEventEntity event = UserEventEntity.builder()
                .id(id)
                .username("testUser ")
                .eventType("initialEvent")
                .message("Initial message")
                .createdAt(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .updatedAt(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .build();

        userEventRepository.save(event);

        event.setEventType("updatedEvent");
        event.setMessage("Updated message");
        LocalDateTime updatedTime = LocalDateTime.now();
        event.setUpdatedAt(updatedTime);
        userEventRepository.save(event);

        UserEventEntity updatedEvent = userEventRepository.findById(id).orElse(null);

        assertThat(updatedEvent).isNotNull();
        assertThat(updatedEvent.getEventType()).isEqualTo("updatedEvent");
        assertThat(updatedEvent.getMessage()).isEqualTo("Updated message");

        // Логи контейнера MongoDB для диагностики
        // System.out.println(mongoDBContainer.getLogs());
    }

    @Test
    void deleteUserEventById() {
        ObjectId id = new ObjectId();

        UserEventEntity event = UserEventEntity.builder()
                .id(id)
                .username("testUser ")
                .eventType("initialEvent")
                .message("Initial message")
                .createdAt(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .updatedAt(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .build();

        userEventRepository.save(event);
        userEventRepository.deleteById(id);

        assertThat(userEventRepository.count()).isZero();

        // Логи контейнера MongoDB для диагностики
        // System.out.println(mongoDBContainer.getLogs());
    }

    @Test
    void findAllUserEvents() {
        UserEventEntity event1 = UserEventEntity.builder()
                .id(new ObjectId())
                .username("user1")
                .eventType("event1")
                .message("Message 1")
                .createdAt(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .updatedAt(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .build();

        UserEventEntity event2 = UserEventEntity.builder()
                .id(new ObjectId())
                .username("user2")
                .eventType("event2")
                .message("Message 2")
                .createdAt(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .updatedAt(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .build();

        userEventRepository.save(event1);
        userEventRepository.save(event2);

        List<UserEventEntity> events = userEventRepository.findAll();

        assertThat(events).hasSize(2);

        // Логи контейнера MongoDB для диагностики
        // System.out.println(mongoDBContainer.getLogs());
    }

    @Test
    void deleteAllUserEvents() {
        UserEventEntity event1 = UserEventEntity.builder()
                .id(new ObjectId())
                .username("user1")
                .eventType("event1")
                .message("Message 1")
                .createdAt(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .updatedAt(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .build();

        UserEventEntity event2 = UserEventEntity.builder()
                .id(new ObjectId())
                .username("user2")
                .eventType("event2")
                .message("Message 2")
                .createdAt(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .updatedAt(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .build();

        userEventRepository.save(event1);
        userEventRepository.save(event2);

        userEventRepository.deleteAll();

        assertThat(userEventRepository.count()).isZero();

        // Логи контейнера MongoDB для диагностики
        // System.out.println(mongoDBContainer.getLogs());
    }
}
