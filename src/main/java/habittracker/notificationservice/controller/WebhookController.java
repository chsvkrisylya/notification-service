package habittracker.notificationservice.controller;

import habittracker.notificationservice.bot.MyTelegramBot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@RestController
public class WebhookController {

    private static final Logger LOGGER = LoggerFactory.getLogger(WebhookController.class);
    private final MyTelegramBot myTelegramBot;

    public WebhookController(MyTelegramBot myTelegramBot) {
        this.myTelegramBot = myTelegramBot;
    }

    @PostMapping("/webhook")
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String messageText = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();

            LOGGER.info("Received message: '{}' from chatId: {}", messageText, chatId);

            SendMessage message = new SendMessage();
            message.setChatId(String.valueOf(chatId));
            message.setText("Вы сказали: " + messageText);

            try {
                myTelegramBot.execute(message);
                LOGGER.info("Sent message: '{}' to chatId: {}", message.getText(), chatId);
            } catch (TelegramApiException e) {
                LOGGER.error("Failed to send message to chatId: {}", chatId, e);
            }
        }
    }
}
