package habittracker.notificationservice.model;

import lombok.Builder;
import lombok.Data;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Builder
@Data
@Document(collection = "user_events_collection")
public class UserEventEntity {

    @Id
    private ObjectId id;

    private String username;

    private String eventType;

    private String message;

    private List<String> recipientIds;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public UserEventEntity(ObjectId id, String username, String eventType, String message,
                           List<String> recipientIds, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.username = username;
        this.eventType = eventType;
        this.message = message;
        this.recipientIds = recipientIds;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
}