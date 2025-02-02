package habittracker.notificationservice.controller;

import habittracker.notificationservice.dto.RoleDTO;
import habittracker.notificationservice.dto.UserDTO;
import habittracker.notificationservice.dto.UserEventDTO;
import habittracker.notificationservice.service.MailNotificationService;
import habittracker.notificationservice.service.TelegramNotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;


import java.util.HashSet;
import java.util.Set;

@RestController
@Tag(name = "Notifications", description = "API для управления уведомлениями")
@RequestMapping("/notifications")
public class NotificationController {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationController.class);
    private final MailNotificationService notificationService;
    private final TelegramNotificationService telegramNotificationService;

    public NotificationController(MailNotificationService notificationService,
                                  TelegramNotificationService telegramNotificationService) {
        this.notificationService = notificationService;
        this.telegramNotificationService = telegramNotificationService;
    }

    @PostMapping("/users/created")
    @Operation(summary = "Отправка уведомления при создании нового пользователя.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Уведомление успешно отправлено"),
            @ApiResponse(responseCode = "400", description = "Некорректные данные пользователя"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public ResponseEntity<String> sendUserCreatedNotification(
            @RequestBody @Parameter(description = "Событие создания пользователя") UserEventDTO event) {
        notificationService.sendUserCreatedNotification(event);

        try {
            telegramNotificationService.sendUserCreatedNotification(event);
        } catch (TelegramApiException e) {
            LOGGER.error("Не удалось отправить уведомление в Telegram: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ошибка при отправке уведомления в Telegram.");
        }

        return ResponseEntity.ok("Уведомление успешно отправлено.");
    }

    @GetMapping("/users/username/{username}")
    @Operation(summary = "Получить информацию о пользователе по имени")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Пользователь найден"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    public ResponseEntity<UserDTO> getUserByUsername(@PathVariable("username") String username) {
        LOGGER.info("GET /users/username/{}", username);
        // Пример статического пользователя
        RoleDTO roleAdmin = new RoleDTO(1L, "ADMIN", "ROLE_ADMIN");
        RoleDTO roleUser = new RoleDTO(2L, "USER", "ROLE_USER");
        Set<RoleDTO> roles = new HashSet<>();
        roles.add(roleAdmin);
        roles.add(roleUser);
        UserDTO user = new UserDTO(10L, username, "1234567", "test@test.com", roles);
        return ResponseEntity.ok(user);
    }
}
