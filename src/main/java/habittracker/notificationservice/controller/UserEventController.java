package habittracker.notificationservice.controller;

import habittracker.notificationservice.dto.UserEventDTO;
import habittracker.notificationservice.exception.EntityNotFoundException;
import habittracker.notificationservice.service.MailNotificationService;
import habittracker.notificationservice.service.TelegramNotificationService;
import habittracker.notificationservice.service.UserEventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "User Events", description = "API for managing user events")
public class UserEventController {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserEventController.class);
    private final UserEventService userEventService;
    private final TelegramNotificationService telegramNotificationService;
    private final MailNotificationService mailNotificationService;

    @Autowired
    public UserEventController(UserEventService userEventService,
                               TelegramNotificationService telegramNotificationService,
                               MailNotificationService mailNotificationService) {
        this.userEventService = userEventService;
        this.telegramNotificationService = telegramNotificationService;
        this.mailNotificationService = mailNotificationService;
    }

    @PostMapping("/userEvent")
    @Operation(summary = "Create a new user event")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User event created successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<UserEventDTO> postUserEvent(@RequestBody UserEventDTO userEventDTO) {
        LOGGER.info("POST /userEvent {}", userEventDTO.username());
        UserEventDTO savedUserEvent = userEventService.save(userEventDTO);

        try {
            telegramNotificationService.sendUserCreatedNotification(savedUserEvent);
            mailNotificationService.sendUserCreatedNotification(savedUserEvent);
        } catch (TelegramApiException e) {
            LOGGER.error("Failed to send Telegram notification: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (Exception e) {
            LOGGER.error("Failed to send Mail notification: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(savedUserEvent);
    }

    @GetMapping("/userEvents")
    @Operation(summary = "Get all user events")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list of user events")
    public ResponseEntity<List<UserEventDTO>> getUserEvents() {
        LOGGER.info("GET /userEvents");
        List<UserEventDTO> userEvents = userEventService.findAll();
        return ResponseEntity.ok(userEvents);
    }

    @GetMapping("/userEvent/{id}")
    @Operation(summary = "Get a user event by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User event found"),
            @ApiResponse(responseCode = "404", description = "User event not found")
    })
    public ResponseEntity<UserEventDTO> getUserEventDTO(@PathVariable("id") String id) {
        LOGGER.info("GET /userEvent/{}", id);
        try {
            UserEventDTO userEvent = userEventService.findOne(id);
            return ResponseEntity.ok(userEvent);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @DeleteMapping("/userEvents")
    @Operation(summary = "Delete all user events")
    @ApiResponse(responseCode = "200", description = "All user events deleted")
    public ResponseEntity<Long> deleteUserEvents() {
        LOGGER.info("DELETE /userEvents");
        long deletedCount = userEventService.deleteAll();
        return ResponseEntity.ok(deletedCount);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public final ResponseEntity<String> handleNotFoundExceptions(EntityNotFoundException e) {
        if (LOGGER.isDebugEnabled()) {
            LOGGER.info("=> UserEvent not found: {}", e.toString());
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User event not found");
    }

    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public final ResponseEntity<String> handleAllExceptions(RuntimeException e) {
        LOGGER.error("=> Internal server error.", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Internal server error");
    }

    @GetMapping("/userEvent/send-notification")
    @Operation(summary = "Send notification for a test user event")
    @ApiResponse(responseCode = "200", description = "Notification sent")
    public ResponseEntity<Void> sendUserCreatedNotification() {
        String newUser = "newUserCreated";
        UserEventDTO userEventDTO = new UserEventDTO(
                null, // id
                "TestEventType", // eventType
                newUser, // username
                "Test message", // message
                List.of("recipient1", "recipient2"), // recipientIds
                "123456789", // phoneNumber
                "testemail@mail.ru", // email
                LocalDateTime.now(), // createdAt
                LocalDateTime.now() // updatedAt
        );
        mailNotificationService.sendUserCreatedNotification(userEventDTO);
        return ResponseEntity.ok().build();
    }
}
