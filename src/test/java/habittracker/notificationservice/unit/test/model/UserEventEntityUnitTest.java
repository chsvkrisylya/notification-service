package habittracker.notificationservice.unit.test.model;

import habittracker.notificationservice.model.UserEventEntity;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class UserEventEntityUnitTest {

    @Test
    void equalsAndHashCodeSameObjectsTest() {
        LocalDateTime now = LocalDateTime.now();
        ObjectId id = ObjectId.get();
        List<String> recipientIds = List.of("recipient1", "recipient2");

        UserEventEntity userEventEntity1 = new UserEventEntity(
                id,
                "username",
                "eventType",
                "message",
                recipientIds, now, now
        );

        UserEventEntity userEventEntity2 = new UserEventEntity(
                id,
                "username",
                "eventType",
                "message",
                recipientIds, now, now
        );

        assertThat(userEventEntity1)
                .as("Объекты равны")
                .isEqualTo(userEventEntity2);

        assertThat(userEventEntity1)
                .as("Хэш-коды равны")
                .hasSameHashCodeAs(userEventEntity2);
    }

    @Test
    void equalsAndHashCodeDifferentObjectsTest() {
        List<String> recipientIds1 = List.of("recipient1");
        List<String> recipientIds2 = List.of("recipient2");

        UserEventEntity userEventEntity1 = new UserEventEntity(
                new ObjectId(),
                "username",
                "eventType",
                "message",
                recipientIds1,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        UserEventEntity userEventEntity2 = new UserEventEntity(
                new ObjectId(),
                "username2",
                "eventType2",
                "message2",
                recipientIds2,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        assertThat(userEventEntity1)
                .as("Объекты не равны")
                .isNotEqualTo(userEventEntity2);

        assertThat(userEventEntity1.hashCode())
                .as("Хэш-коды не равны")
                .isNotEqualTo(userEventEntity2.hashCode());
    }

    @Test
    void equalsNullTest() {
        List<String> recipientIds = List.of("recipient1");
        UserEventEntity userEventEntity = new UserEventEntity(
                new ObjectId(),
                "username",
                "eventType",
                "message",
                recipientIds,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        assertThat(userEventEntity)
                .as("Объект не равен null")
                .isNotNull();
    }

    @Test
    void equalsDifferentClass() {
        List<String> recipientIds = List.of("recipient1");
        UserEventEntity userEventEntity = new UserEventEntity(
                new ObjectId(),
                "username",
                "eventType",
                "message",
                recipientIds,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        String userEventEntity2 = "1";

        assertThat(userEventEntity)
                .as("Объекты не равны, так как они разных классов")
                .isNotEqualTo(userEventEntity2);
    }
}