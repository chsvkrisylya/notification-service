package habittracker.notificationservice.bot;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.bots.DefaultBotOptions;

public abstract class CustomTelegramBot extends TelegramLongPollingBot {

    protected CustomTelegramBot(DefaultBotOptions options, String botToken) {
        super(options, botToken);
    }

}
