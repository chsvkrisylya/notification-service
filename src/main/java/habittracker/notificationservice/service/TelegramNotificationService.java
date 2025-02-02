package habittracker.notificationservice.service;

import habittracker.notificationservice.bot.MyTelegramBot;
import habittracker.notificationservice.dto.UserEventDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Service
public class TelegramNotificationService {
    private static final Logger LOGGER = LoggerFactory.getLogger(TelegramNotificationService.class);
    private final MyTelegramBot myTelegramBot;

    public TelegramNotificationService(MyTelegramBot myTelegramBot) {
        this.myTelegramBot = myTelegramBot;
    }

    public void sendNotification(String message, String chatId) throws TelegramApiException {
        LOGGER.info("Sending Telegram notification: {}", message);
        SendMessage sendMessage = new SendMessage();
        sendMessage.setChatId(chatId);
        sendMessage.setText(message);

        try {
            myTelegramBot.execute(sendMessage);
            LOGGER.info("Notification sent successfully.");
        } catch (TelegramApiException e) {
            LOGGER.error("Failed to send notification: {}", e.getMessage());
        }
    }

    public void sendUserCreatedNotification(UserEventDTO event) throws TelegramApiException {
        String message = "New user created: " + event.username();
        String chatId = "your_chat_id"; // замените на реальное значение
        sendNotification(message, chatId);
    }
}
