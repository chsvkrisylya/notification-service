package habittracker.notificationservice.kafka.listener;

import habittracker.notificationservice.dto.UserEventDTO;
import habittracker.notificationservice.service.MailNotificationService;
import habittracker.notificationservice.service.TelegramNotificationService;
import habittracker.notificationservice.service.UserEventService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Component
@Transactional
public class UserEventHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(UserEventHandler.class);

    private final UserEventService userEventService;
    private final MailNotificationService notificationServiceMongoDB;
    private final TelegramNotificationService telegramNotificationService;

    public UserEventHandler(UserEventService userEventService,
                            MailNotificationService notificationServiceMongoDB,
                            TelegramNotificationService telegramNotificationService) {
        this.userEventService = userEventService;
        this.notificationServiceMongoDB = notificationServiceMongoDB;
        this.telegramNotificationService = telegramNotificationService;
    }

    @KafkaListener(topics = "${notification.mail.account}", groupId = "notification-service-group")
    public void handle(UserEventDTO event) throws TelegramApiException {
        LOGGER.info("Received a UserEventDTO [event type: {}] with username:{}: ", event.eventType(), event.username());
        switch (event.eventType()) {
            case "newUserCreated":
                notificationServiceMongoDB.sendUserCreatedNotification(event);
                telegramNotificationService.sendUserCreatedNotification(event);
                break;
            case "userUpdated":
                notificationServiceMongoDB.sendUserUpdatedNotification(event);
                // Предположим, что у вас есть способ получить chatId
                String chatId = "your_chat_id"; // замените на реальное значение
                telegramNotificationService.sendNotification("User updated: " + event.username(), chatId);
                break;

            default:
                LOGGER.error("Not a valid event type");
        }

        userEventService.save(event);
    }
}