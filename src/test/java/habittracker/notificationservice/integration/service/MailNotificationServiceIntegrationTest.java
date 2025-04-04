package habittracker.notificationservice.integration.service;

import habittracker.notificationservice.dto.UserEventDTO;
import habittracker.notificationservice.service.MailNotificationService;
import habittracker.notificationservice.ApplicationProperties;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Testcontainers;

import jakarta.mail.internet.MimeMessage;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

@Testcontainers
class MailNotificationServiceIntegrationTest {

    private MailNotificationService mailNotificationService;
    private JavaMailSender emailSender;

    private static final GenericContainer<?> MAIL_HOG = new GenericContainer<>("mailhog/mailhog:latest")
            .withExposedPorts(1025, 8025)
            .waitingFor(Wait.forListeningPort());

    @BeforeEach
    public void setUp() {
        MAIL_HOG.start();

        ApplicationProperties applicationProperties =
                new ApplicationProperties("support@habittracker.com", "test_token", "test_username");

        emailSender = new JavaMailSenderImpl();
        ((JavaMailSenderImpl) emailSender).setHost(MAIL_HOG.getHost());
        ((JavaMailSenderImpl) emailSender).setPort(MAIL_HOG.getMappedPort(1025));

        mailNotificationService = new MailNotificationService(emailSender, applicationProperties);
    }

    @Test
    @DisplayName("Test: Should send a notification when a user is created")
    void shouldSendUserCreatedNotification() throws Exception {
        UserEventDTO event = new UserEventDTO(
                "1", "CREATE", "tes1", "User  created successfully",
                List.of("recipientId1"), "1234567890", "tes1@habittracker.com",
                LocalDateTime.now(), LocalDateTime.now());

        MimeMessage mimeMessage = emailSender.createMimeMessage();
        MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage, "utf-8");

        messageHelper.setFrom("support@habittracker.com");
        messageHelper.setTo(event.email());
        messageHelper.setSubject("New User Created Notification");
        messageHelper.setText("Your account with phoneNumber: " + event.phoneNumber() + " has been created.");

        mailNotificationService.sendUserCreatedNotification(event);

        String receivedMessage = getLastReceivedEmail();

        assertThat(receivedMessage)
                .isNotNull()
                .contains("Your account with phoneNumber: 1234567890 has been created successfully");
    }

    @Test
    @DisplayName("Test: Should send a notification when a user is updated")
    void shouldSendUserUpdatedNotification() throws Exception {
        UserEventDTO event = new UserEventDTO(
                "1", "UPDATE", "tes1", "User  updated successfully",
                List.of("recipientId1"), "1234567890", "tes1@habittracker.com",
                LocalDateTime.now(), LocalDateTime.now());

        mailNotificationService.sendUserUpdatedNotification(event);

        String receivedMessage = getLastReceivedEmail();

        assertThat(receivedMessage)
                .isNotNull()
                .contains("Your account with phoneNumber: 1234567890 has been updated successfully");
    }

    @Test
    @DisplayName("Test: Should throw an exception when the email is null for CREATE event")
    void shouldThrowExceptionWhenEmailIsNullForCreateEvent() {
        UserEventDTO event = new UserEventDTO(
                "1", "CREATE", "tes1", "User  created successfully",
                List.of("recipientId1"), "1234567890", null,
                LocalDateTime.now(), LocalDateTime.now());

        assertThatThrownBy(() -> {
            mailNotificationService.sendUserCreatedNotification(event);
        }).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Test: Should throw an exception when the email is empty for CREATE event")
    void shouldThrowExceptionWhenEmailIsEmptyForCreateEvent() {
        UserEventDTO event = new UserEventDTO(
                "1", "CREATE", "tes1", "User  created successfully",
                List.of("recipientId1"), "1234567890", "",
                LocalDateTime.now(), LocalDateTime.now());

        assertThatThrownBy(() -> {
            mailNotificationService.sendUserCreatedNotification(event);
        }).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Test: Should throw an exception when the email is invalid for CREATE event")
    void shouldThrowExceptionWhenEmailIsInvalidForCreateEvent() {
        UserEventDTO event = new UserEventDTO(
                "1", "CREATE", "tes1", "User  created successfully",
                List.of("recipientId1"), "1234567890", "invalid-email",
                LocalDateTime.now(), LocalDateTime.now());

        assertThatThrownBy(() -> {
            mailNotificationService.sendUserCreatedNotification(event);
        }).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Test: Should throw an exception when the email is null for UPDATE event")
    void shouldThrowExceptionWhenEmailIsNullForUpdateEvent() {
        UserEventDTO event = new UserEventDTO(
                "1", "UPDATE", "tes1", "User  updated successfully",
                List.of("recipientId1"), "1234567890", null,
                LocalDateTime.now(), LocalDateTime.now());

        assertThatThrownBy(() -> {
            mailNotificationService.sendUserUpdatedNotification(event);
        }).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Test: Should throw an exception when the email is empty for UPDATE event")
    void shouldThrowExceptionWhenEmailIsEmptyForUpdateEvent() {
        UserEventDTO event = new UserEventDTO(
                "1", "UPDATE", "tes1", "User  updated successfully",
                List.of("recipientId1"), "1234567890", "",
                LocalDateTime.now(), LocalDateTime.now());

        assertThatThrownBy(() -> {
            mailNotificationService.sendUserUpdatedNotification(event);
        }).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Test: Should throw an exception when the email is invalid for UPDATE event")
    void shouldThrowExceptionWhenEmailIsInvalidForUpdateEvent() {
        UserEventDTO event = new UserEventDTO(
                "1", "UPDATE", "tes1", "User  updated successfully",
                List.of("recipientId1"), "1234567890", "invalid-email",
                LocalDateTime.now(), LocalDateTime.now());

        assertThatThrownBy(() -> {
            mailNotificationService.sendUserUpdatedNotification(event);
        }).isInstanceOf(IllegalArgumentException.class);

    }

    @Test
    @DisplayName("Test: Should throw an exception when SMTP server is not available for CREATE event")
    void shouldThrowExceptionWhenSmtpServerIsNotAvailableForCreateEvent() {
        GenericContainer<?> unavailableMailhog = new GenericContainer<>("mailhog/mailhog:latest")
                .withExposedPorts(1026, 8026);

        unavailableMailhog.stop();

        ApplicationProperties applicationProperties =
                new ApplicationProperties("support@habittracker.com", "test_token", "test_username");

        emailSender = new JavaMailSenderImpl();
        ((JavaMailSenderImpl) emailSender).setHost(unavailableMailhog.getHost());
        ((JavaMailSenderImpl) emailSender).setPort(1026);

        mailNotificationService = new MailNotificationService(emailSender, applicationProperties);

        UserEventDTO event = new UserEventDTO(
                "1", "CREATE", "tes1", "User  created successfully",
                List.of("recipientId1"), "1234567890", "tes1@habittracker.com",
                LocalDateTime.now(), LocalDateTime.now());

        assertThatThrownBy(() -> {
            mailNotificationService.sendUserCreatedNotification(event);
        }).isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("Test: Should throw an exception when SMTP server is not available for UPDATE event")
    void shouldThrowExceptionWhenSmtpServerIsNotAvailableForUpdateEvent() {
        GenericContainer<?> unavailableMailhog = new GenericContainer<>("mailhog/mailhog:latest")
                .withExposedPorts(1026, 8026);

        unavailableMailhog.stop();

        ApplicationProperties applicationProperties =
                new ApplicationProperties("support@habittracker.com", "test_token", "test_username");

        emailSender = new JavaMailSenderImpl();
        ((JavaMailSenderImpl) emailSender).setHost(unavailableMailhog.getHost());
        ((JavaMailSenderImpl) emailSender).setPort(1026);

        mailNotificationService = new MailNotificationService(emailSender, applicationProperties);

        UserEventDTO event = new UserEventDTO(
                "1", "UPDATE", "tes1", "User  updated successfully",
                List.of("recipientId1"), "1234567890", "tes1@habittracker.com",
                LocalDateTime.now(), LocalDateTime.now());

        assertThatThrownBy(() -> {
            mailNotificationService.sendUserUpdatedNotification(event);
        }).isInstanceOf(RuntimeException.class);
    }

    private String getLastReceivedEmail() throws Exception {
        String url = String.format("http://%s:%d/api/v2/messages", MAIL_HOG.getHost(), MAIL_HOG.getMappedPort(8025));
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder().url(url).build();

        try (Response response = client.newCall(request).execute()) {
            if (response.body() != null) {
                return response.body().string();
            } else {
                throw new RuntimeException("Response body is null");
            }
        }
    }

    @AfterEach
    public void tearDown() {
        MAIL_HOG.stop();
    }
}
