package habittracker.notificationservice.bot;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.DefaultBotOptions;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.springframework.beans.factory.annotation.Qualifier;

@Component
public class MyTelegramBot extends CustomTelegramBot {

    private String botUsername;

    public MyTelegramBot(@Qualifier("customBotOptions") DefaultBotOptions options,
                         @Value("${notification.telegram.bot-token}") String botToken) {
        super(options, botToken);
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
        // Обработка обновлений
    }
}
