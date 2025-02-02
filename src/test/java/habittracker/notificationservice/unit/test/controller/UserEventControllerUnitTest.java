package habittracker.notificationservice.unit.test.controller;

import habittracker.notificationservice.controller.UserEventController;
import habittracker.notificationservice.dto.UserEventDTO;
import habittracker.notificationservice.service.UserEventService;
import habittracker.notificationservice.service.MailNotificationService;
import habittracker.notificationservice.service.TelegramNotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals; // Добавлено
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserEventControllerUnitTest {

    @Mock
    UserEventService userEventService;

    @Mock
    TelegramNotificationService telegramNotificationService;

    @Mock
    MailNotificationService mailNotificationService;

    @InjectMocks
    UserEventController userEventController;

    private UserEventDTO testEvent;
    private UserEventDTO invalidEvent;

    @BeforeEach
    void setUp() {
        testEvent = new UserEventDTO(
                "1",
                "USER_CREATED",
                "TestUser",
                "Sample message",
                List.of("recipientId1"),
                "1234567890",
                "test@example.com",
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        invalidEvent = new UserEventDTO(
                null,
                "USER_CREATED",
                null,
                "Invalid message",
                null,
                null,
                "invalidEmail",
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }

    @Test
    @DisplayName("Создание события")
    void postUserEventTest() throws TelegramApiException {
        when(userEventService.save(any(UserEventDTO.class))).thenReturn(testEvent);
        doNothing().when(telegramNotificationService).sendUserCreatedNotification(any(UserEventDTO.class));
        doNothing().when(mailNotificationService).sendUserCreatedNotification(any(UserEventDTO.class));

        ResponseEntity<UserEventDTO> response = userEventController.postUserEvent(testEvent);

        assertThat(response.getStatusCode().value()).isEqualTo(201);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).isEqualTo(testEvent);
    }

    @Test
    @DisplayName("Получение всех событий пользователя")
    void getUserEventTest() {
        when(userEventService.findAll()).thenReturn(List.of(testEvent));

        ResponseEntity<List<UserEventDTO>> response = userEventController.getUserEvents();

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).isEqualTo(List.of(testEvent));
    }

    @Test
    @DisplayName("Получение события по ID")
    void getUserEventById() {
        when(userEventService.findOne("1")).thenReturn(testEvent);

        ResponseEntity<UserEventDTO> response = userEventController.getUserEventDTO("1");

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).isEqualTo(testEvent);
    }

    @Test
    @DisplayName("Удаление всех событий")
    void deleteUserEventsTest() {
        when(userEventService.deleteAll()).thenReturn(3L);

        ResponseEntity<Long> response = userEventController.deleteUserEvents();

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isEqualTo(3L);
    }

    // Негативные тесты

    @Test
    @DisplayName("Создание события с неверными данными")
    void postInvalidUserEventTest() {
        when(userEventService.save(any(UserEventDTO.class)))
                .thenThrow(new IllegalArgumentException("Некорректные данные события"));

        IllegalArgumentException thrown = assertThrows(
                IllegalArgumentException.class,
                () -> userEventController.postUserEvent(invalidEvent),
                "Ожидалось, что postUserEvent() выбросит исключение, но этого не произошло"
        );
        assertThat(thrown.getMessage()).contains("Некорректные данные события");
    }

    @Test
    @DisplayName("Получение события по несуществующему ID")
    void getUserEventByInvalidId() {
        when(userEventService.findOne("999")).thenThrow(new IllegalArgumentException("Событие не найдено"));

        IllegalArgumentException thrown = assertThrows(
                IllegalArgumentException.class,
                () -> userEventController.getUserEventDTO("999"),
                "Ожидалось, что getUserEventDTO() выбросит исключение, но этого не произошло"
        );

        assertThat(thrown.getMessage()).contains("Событие не найдено");
    }

    @Test
    @DisplayName("Удаление всех событий, когда событий нет")
    void deleteUserEventsWhenNoneExist() {
        when(userEventService.deleteAll()).thenReturn(0L);

        ResponseEntity<Long> response = userEventController.deleteUserEvents();

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isZero();
    }

    // Эксепшен тесты
    @Test
    @DisplayName("Ошибка при сохранении события")
    void postUserEventExceptionTest() {
        when(userEventService.save(any(UserEventDTO.class)))
                .thenThrow(new RuntimeException("Произошла непредвиденная ошибка"));

        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> userEventController.postUserEvent(testEvent),
                "Ожидалось, что postUserEvent() выбросит исключение, но этого не произошло"
        );

        assertThat(thrown.getMessage()).contains("Произошла непредвиденная ошибка");
    }

    @Test
    @DisplayName("Ошибка при отправке уведомления в Telegram")
    void postUserEventTelegramExceptionTest() throws TelegramApiException {
        when(userEventService.save(any(UserEventDTO.class))).thenReturn(testEvent);
        doThrow(new TelegramApiException("Ошибка при отправке")).when(telegramNotificationService)
                .sendUserCreatedNotification(any(UserEventDTO.class));

        ResponseEntity<UserEventDTO> response = userEventController.postUserEvent(testEvent);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode(), "Ожидался статус 500");
    }

    @Test
    @DisplayName("Ошибка при получении события по ID")
    void getUserEventByIdExceptionTest() {
        when(userEventService.findOne("1")).thenThrow(new RuntimeException("Ошибка подключения к базе данных"));

        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> userEventController.getUserEventDTO("1"),
                "Ожидалось, что getUserEventDTO() выбросит исключение, но этого не произошло"
        );

        assertThat(thrown.getMessage()).contains("Ошибка подключения к базе данных");
    }
}