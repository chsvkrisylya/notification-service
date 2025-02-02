package habittracker.notificationservice.config;

import habittracker.notificationservice.bot.MyTelegramBot;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.bots.DefaultBotOptions;

@Configuration
public class TelegramBotConfig {

    @Value("${telegram.bot.proxy.host:}")
    private String proxyHost;

    @Value("${telegram.bot.proxy.port:0}")
    private int proxyPort;

    @Value("${telegram.bot.proxy.type:}")
    private DefaultBotOptions.ProxyType proxyType;

    @Bean
    public DefaultBotOptions customBotOptions() {
        DefaultBotOptions options = new DefaultBotOptions();
        if (!proxyHost.isEmpty()) {
            options.setProxyHost(proxyHost);
            options.setProxyPort(proxyPort);
            options.setProxyType(proxyType);
        }
        return options;
    }

    @Bean
    public MyTelegramBot myTelegramBot(@Qualifier("customBotOptions") DefaultBotOptions options,
                                       @Value("${notification.telegram.bot-token}") String botToken) {
        return new MyTelegramBot(options, botToken);
    }
}
