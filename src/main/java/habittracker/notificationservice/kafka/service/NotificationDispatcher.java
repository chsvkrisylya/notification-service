package habittracker.notificationservice.kafka.service;

import habittracker.notificationservice.dto.ReminderNotificationMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationDispatcher {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationDispatcher.class);

    //TODO Реализовать отправку уведомлений через нужный сервис
    public void dispatch(ReminderNotificationMessage message) {
        switch (message.getNotificationChannel()) {
            case EMAIL:
                LOGGER.info("Отправка email-уведомления с содержанием: {}", message.getMessageContent());
                break;
            case PUSH:
                LOGGER.info("Отправка push-уведомления с содержанием: {}", message.getMessageContent());
                break;
            case SMS:
                LOGGER.info("Отправка SMS-уведомления с содержанием: {}", message.getMessageContent());
                break;
            case TELEGRAM:
                LOGGER.info("Отправка TELEGRAM-уведомления с содержанием: {}", message.getMessageContent());
                break;
            default:
                LOGGER.warn("Неизвестный канал уведомлений: {}", message.getNotificationChannel());
        }
    }
}
