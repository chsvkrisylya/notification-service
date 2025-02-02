package habittracker.notificationservice.dto;

import habittracker.notificationservice.model.UserEventEntity;
import org.bson.types.ObjectId;
import java.util.List;
import java.time.LocalDateTime;

public record UserEventDTO(
        String id,
        String eventType,
        String username,
        String message,
        List<String> recipientIds,
        String phoneNumber,
        String email,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static UserEventDTO fromEntity(UserEventEntity entity, UserDTO userDTO) {
        return new UserEventDTO(
                entity.getId() != null ? entity.getId().toHexString() : null,
                entity.getEventType(),
                entity.getUsername(),
                entity.getMessage(),
                entity.getRecipientIds(),
                userDTO.phoneNumber(),
                userDTO.email(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

        public UserEventEntity toUserEventEntity() {
            return new UserEventEntity(
                    id != null ? new ObjectId(id) : new ObjectId(),
                    username,
                    eventType,
                    message,
                    recipientIds,
                    createdAt != null ? createdAt : LocalDateTime.now(),
                    updatedAt != null ? updatedAt : LocalDateTime.now()
            );
        }

    }