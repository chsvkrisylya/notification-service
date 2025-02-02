package habittracker.notificationservice.unit.test.service;

import habittracker.notificationservice.ApplicationProperties;
import habittracker.notificationservice.dto.UserEventDTO;
import habittracker.notificationservice.service.MailNotificationService;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import java.time.LocalDateTime;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.List;

class MailNotificationServiceUnitTest {

    @Mock
    private JavaMailSender emailSender;

    @Mock
    private ApplicationProperties properties;

    @Mock
    private MimeMessage mimeMessage;

    @InjectMocks
    private MailNotificationService mailNotificationService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(emailSender.createMimeMessage()).thenReturn(mimeMessage);
        when(properties.supportEmail()).thenReturn("support@example.com");
    }

    @Test
    @DisplayName("Отправка уведомления на email о создании пользователя")
    void sendUserCreatedNotification() throws Exception {
        UserEventDTO event = new UserEventDTO(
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

        mailNotificationService.sendUserCreatedNotification(event);

        verify(emailSender).createMimeMessage();

        verify(properties).supportEmail();

        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "utf-8");
        helper.setFrom("support@example.com");
        helper.setTo("test@example.com");
        helper.setSubject("New User Created Notification");
        helper.setText("""
                ===================================================
                NEW User Created Notification
                ----------------------------------------------------
                EventID: 1
                Dear TestUser,
                Your account with phoneNumber: 1234567890 has been created successfully.

                Thanks,
                Habit-tracker Team
                ===================================================
                """);

        verify(emailSender).send(mimeMessage);
    }

    @Test
    @DisplayName("Отправка уведомления на email об обновлении пользователя")
    void sendUserUpdatedNotification() throws Exception {
        UserEventDTO event = new UserEventDTO(
                "1",
                "USER_UPDATED",
                "TestUser",
                null, // или другое значение для message
                List.of("recipientId1", "recipientId2"),
                "1234567890",
                "test@example.com",
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        mailNotificationService.sendUserUpdatedNotification(event);

        verify(emailSender).createMimeMessage();
        verify(properties).supportEmail();

        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "utf-8");
        helper.setFrom("support@example.com");
        helper.setTo("test@example.com");
        helper.setSubject("User Updated Notification");
        helper.setText("""
                ===================================================
                User Updated Notification
                ----------------------------------------------------
                EventID: 1
                Dear TestUser,
                Your account with phoneNumber: 1234567890 has been updated successfully.

                Thanks,
                Habit-tracker Team
                ===================================================
                """);

        verify(emailSender).send(mimeMessage);
    }
}
