package habittracker.notificationservice.unit.test.controller;

import habittracker.notificationservice.controller.NotificationController;
import habittracker.notificationservice.dto.UserEventDTO;
import habittracker.notificationservice.service.MailNotificationService;
import habittracker.notificationservice.service.TelegramNotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.time.LocalDateTime;
import java.util.List;
import static org.mockito.Mockito.doThrow;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class NotificationControllerUnitTest {

    @Mock
    private MailNotificationService mailNotificationService;

    @Mock
    private TelegramNotificationService telegramNotificationService;

    @InjectMocks
    private NotificationController notificationController;

    private UserEventDTO userEventDTO;

    @BeforeEach
    public void setUp() {
        userEventDTO = new UserEventDTO(
                "1",
                "USER_CREATED",
                "TestUser",
                "test@example.com",
                List.of("recipientId1", "recipientId2"),
                "1234567890",
                "test@example.com",
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }

    @Test
    @DisplayName("Отправка уведомления о создании пользователя")
    void sendUserCreatedNotificationTest() throws TelegramApiException {
        doThrow(new TelegramApiException("Ошибка Telegram API"))
                .when(telegramNotificationService)
                .sendUserCreatedNotification(userEventDTO);

        notificationController.sendUserCreatedNotification(userEventDTO);

        verify(mailNotificationService, times(1)).sendUserCreatedNotification(userEventDTO);
        verify(telegramNotificationService, times(1)).sendUserCreatedNotification(userEventDTO);
    }
}