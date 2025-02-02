package habittracker.notificationservice.unit.test.service;

import habittracker.notificationservice.bot.MyTelegramBot;
import habittracker.notificationservice.dto.UserEventDTO;
import habittracker.notificationservice.service.TelegramNotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.doThrow;

import java.util.List;

public class TelegramNotificationServiceTest {

    @Mock
    private MyTelegramBot myTelegramBot;

    @InjectMocks
    private TelegramNotificationService telegramNotificationService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testSendUserCreatedNotificationWithDTO() throws TelegramApiException {
        UserEventDTO event = new UserEventDTO("id", "newUserCreated", "username", "Test message",
                List.of("1"), "1234567890", "email@example.com", null, null);
        telegramNotificationService.sendUserCreatedNotification(event);

        verify(myTelegramBot, times(1)).execute(any(SendMessage.class));
    }

    @Test
    public void testSendNotificationThrowsException() throws TelegramApiException {
        doThrow(new TelegramApiException("API Error")).when(myTelegramBot).execute(any(SendMessage.class));

        UserEventDTO event = new UserEventDTO("id", "newUserCreated", "username", "Test message",
                List.of("1"), "1234567890", "email@example.com", null, null);
        try {
            telegramNotificationService.sendUserCreatedNotification(event);
        } catch (TelegramApiException e) {
            verify(myTelegramBot, times(1)).execute(any(SendMessage.class));
        }
    }

    @Test
    public void testOnTaskAssigned() throws TelegramApiException {
        telegramNotificationService.sendNotification("Task assigned", "chatId");

        verify(myTelegramBot, times(1)).execute(any(SendMessage.class));
    }

    @Test
    public void testOnStatusUpdated() throws TelegramApiException {
        telegramNotificationService.sendNotification("Status updated", "chatId");

        verify(myTelegramBot, times(1)).execute(any(SendMessage.class));
    }

    @Test
    public void testSendDailyReport() throws TelegramApiException {
        telegramNotificationService.sendNotification("Daily report", "default_chat_id");

        verify(myTelegramBot, times(1)).execute(any(SendMessage.class));
    }

    @Test
    public void testSendWeeklyReport() throws TelegramApiException {
        telegramNotificationService.sendNotification("Weekly report", "default_chat_id");

        verify(myTelegramBot, times(1)).execute(any(SendMessage.class));
    }

    @Test
    public void testSendCustomNotification() throws TelegramApiException {
        telegramNotificationService.sendNotification("Custom message", "chatId");

        verify(myTelegramBot, times(1)).execute(any(SendMessage.class));
    }
}
