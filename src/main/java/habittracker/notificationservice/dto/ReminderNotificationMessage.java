package habittracker.notificationservice.dto;

import habittracker.notificationservice.utils.enums.NotificationChannel;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ReminderNotificationMessage {
    private Long reminderId;
    private Long userId;
    private Long habitId;
    private NotificationChannel notificationChannel;
    private String messageContent;
}
