package habittracker.notificationservice;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "notification")
public record ApplicationProperties(
        String supportEmail,
        String telegramBotToken,
        String telegramBotUsername
//        String usersNew,
//        String updateUsersExchange,
//        String errorUsersQueue
) { }
