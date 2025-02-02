package habittracker.notificationservice.kafka.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import habittracker.notificationservice.dto.ReminderNotificationMessage;
import habittracker.notificationservice.kafka.service.NotificationDispatcher;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ReminderNotificationListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(ReminderNotificationListener.class);

    private final ObjectMapper objectMapper;
    private final NotificationDispatcher notificationDispatcher;

    public ReminderNotificationListener(ObjectMapper objectMapper, NotificationDispatcher notificationDispatcher) {
        this.objectMapper = objectMapper;
        this.notificationDispatcher = notificationDispatcher;
    }

    @KafkaListener(
            topics = "notification_reminders",
            groupId = "notification_service_group",
            containerFactory = "kafkaListenerContainerFactoryReminderNotification"
    )
    public void listen(String message) {
        try {
            ReminderNotificationMessage notificationMessage =
                    objectMapper.readValue(message, ReminderNotificationMessage.class);
            LOGGER.info("Получено сообщение: {}", notificationMessage);
            notificationDispatcher.dispatch(notificationMessage);
        } catch (Exception e) {
            LOGGER.error("Ошибка десериализации сообщения: {}", e.getMessage(), e);
        }
    }
}
