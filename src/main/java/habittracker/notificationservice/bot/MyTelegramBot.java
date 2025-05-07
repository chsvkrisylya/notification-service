package habittracker.notificationservice.bot;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.DefaultBotOptions;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.springframework.beans.factory.annotation.Qualifier;

@Component
public class MyTelegramBot extends CustomTelegramBot {
    private static final Logger LOGGER = LoggerFactory.getLogger(MyTelegramBot.class);

    private String botUsername;

    public MyTelegramBot(@Qualifier("customBotOptions") DefaultBotOptions options,
                         @Value("${notification.telegram.bot-token}") String botToken) {
        super(options, botToken);
        LOGGER.info("Telegram bot initialized with username: {}", botUsername);
    }

    @Value("${notification.telegram.bot-username}")
    public void setBotUsername(String botUsername) {
        this.botUsername = botUsername;
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public void onUpdateReceived(Update update) {
        LOGGER.info("Received update: {}", update);
        if (update.hasMessage() && update.getMessage().hasText()) {
            String messageText = update.getMessage().getText();
            Long chatIdLong = update.getMessage().getChatId();
            String chatId = chatIdLong.toString();
            LOGGER.info("Received message from {}: {}", chatId, messageText);
            try {
                execute(new SendMessage(chatId, "You said: " + messageText));
                LOGGER.info("Sent response to {}", chatId);
            } catch (TelegramApiException e) {
                LOGGER.error("Failed to send message: {}", e.getMessage());
            }
        }
    }
}
