package habittracker.notificationservice.unit.test.model;

import habittracker.notificationservice.model.UserEventEntity;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class UserEventEntityUnitTest {
    @Test
    void equalsAndHashCodeSameObjectsTest() {
        LocalDateTime now = LocalDateTime.now();
        ObjectId id = ObjectId.get();
        List<String> recipientIds = List.of("recipient1", "recipient2");
        UserEventEntity userEventEntity = new UserEventEntity(id, "username", "eventType", "message", recipientIds,
                now, now);
        UserEventEntity userEventEntity2 = new UserEventEntity(id, "username", "eventType", "message", recipientIds,
                now, now);

        assertEquals(userEventEntity, userEventEntity2, "Равны");
        assertEquals(userEventEntity.hashCode(), userEventEntity2.hashCode(), "И по хэшу");
    }

    @Test
    void equalsAndHashCodeDifferentObjectsTest() {
        List<String> recipientIds1 = List.of("recipient1");
        List<String> recipientIds2 = List.of("recipient2");
        UserEventEntity userEventEntity = new UserEventEntity(new ObjectId(),
                "username", "eventType", "message", recipientIds1, LocalDateTime.now(), LocalDateTime.now());
        UserEventEntity userEventEntity2 = new UserEventEntity(new ObjectId(),
                "username2", "eventType2", "message2", recipientIds2, LocalDateTime.now(), LocalDateTime.now());

        assertNotEquals(userEventEntity, userEventEntity2, "Не равны");
        assertNotEquals(userEventEntity.hashCode(), userEventEntity2.hashCode(), "И по хэшу");
    }

    @Test
    void equalsNullTest() {
        List<String> recipientIds = List.of("recipient1");
        UserEventEntity userEventEntity = new UserEventEntity(new ObjectId(), "username", "eventType", "message",
                recipientIds, LocalDateTime.now(), LocalDateTime.now());

        assertNotEquals(null, userEventEntity, "Не равен нуллу");
    }

    @Test
    void equalsDifferentClass() {
        List<String> recipientIds = List.of("recipient1");
        UserEventEntity userEventEntity = new UserEventEntity(new ObjectId(), "username", "eventType", "message",
                recipientIds, LocalDateTime.now(), LocalDateTime.now());
        String userEventEntity2 = "1";

        assertNotEquals(userEventEntity, userEventEntity2, "Не равны с другими классами");
    }
}