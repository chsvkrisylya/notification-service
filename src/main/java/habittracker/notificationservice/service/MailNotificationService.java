package habittracker.notificationservice.service;

import habittracker.notificationservice.ApplicationProperties;
import habittracker.notificationservice.dto.UserEventDTO;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class MailNotificationService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MailNotificationService.class);

    private final JavaMailSender emailSender;
    private final ApplicationProperties properties;

    public MailNotificationService(JavaMailSender emailSender, ApplicationProperties properties) {
        this.emailSender = emailSender;
        this.properties = properties;
    }

    public void sendUserCreatedNotification(UserEventDTO event) {
        String message =
                """
                ===================================================
                NEW User Created Notification
                ----------------------------------------------------
                EventID: %s
                Dear %s,
                Your account with phoneNumber: %s has been created successfully.

                Thanks,
                Habit-tracker Team
                ===================================================
                """
                        .formatted(event.id(), event.username(), event.phoneNumber());
        LOGGER.info("\n{}", message);
        sendEmail(event.email(), "New User Created Notification", message);
    }

    public void sendUserUpdatedNotification(UserEventDTO event) {
        String message =
                """
                ===================================================
                User Updated Notification
                ----------------------------------------------------
                EventID: %s
                Dear %s,
                Your account with phoneNumber: %s has been updated successfully.

                Thanks,
                Habit-tracker Team
                ===================================================
                """
                        .formatted(event.id(), event.username(), event.phoneNumber());
        LOGGER.info("\n{}", message);
        sendEmail(event.email(), "User Updated Notification", message);
    }

//    public void sendUserErrorEventNotification(UserErrorEvent event) {
//        String message =
//                """
//                ===================================================
//                User Processing Failure Notification
//                ----------------------------------------------------
//                Hi %s,
//                The order processing failed for user: %s.
//                Reason: %s
//
//                Thanks,
//                Habit-tracker Team
//                ===================================================
//                """
//                        .formatted(properties.supportEmail(), event.user().username(), event.reason());
//        LOGGER.info("\n{}", message);
//        sendEmail(properties.supportEmail(), "User Processing Failure Notification", message);
//    }

    private void sendEmail(String recipient, String subject, String content) {
        //Добавил проверку, чтобы выкидывало нужный Exception
        if (recipient == null || recipient.isEmpty()) {
            throw new IllegalArgumentException("To address must not be null or empty");
        }

        //Добавил регекс для email, чтобы считывать невалидный email
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        Pattern pattern = Pattern.compile(emailRegex);
        Matcher matcher = pattern.matcher(recipient);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Invalid email address: " + recipient);
        }

        try {
            MimeMessage mimeMessage = emailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "utf-8");
            helper.setFrom(properties.supportEmail());
            helper.setTo(recipient);
            helper.setSubject(subject);
            helper.setText(content);
            emailSender.send(mimeMessage);
            LOGGER.info("Email sent to: {}", recipient);
        } catch (Exception e) {
            throw new RuntimeException("Error while sending email", e);
        }
    }
}
