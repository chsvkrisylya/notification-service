package habittracker.notificationservice.unit.test.service;

import habittracker.notificationservice.dto.UserDTO;
import habittracker.notificationservice.dto.UserEventDTO;
import habittracker.notificationservice.feignclient.UserServiceClient;
import habittracker.notificationservice.model.UserEventEntity;
import habittracker.notificationservice.repository.UserEventMongoRepository;
import habittracker.notificationservice.service.TelegramNotificationService;
import habittracker.notificationservice.service.UserEventServiceImpl;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
public class UserEventServiceUnitTest {

    @Mock
    private UserEventMongoRepository userEventMongoRepository;

    @Mock
    private UserServiceClient userServiceClient;

    @Mock
    private TelegramNotificationService telegramNotificationService;

    @InjectMocks
    private UserEventServiceImpl userEventService;

    private UserDTO testUserDTO;
    private UserEventDTO testUserEventDTO;
    private UserEventEntity testUserEventEntity;

    @BeforeEach
    public void setUp() {
        testUserDTO = new UserDTO(1L, "testUser", "123456789", "test@example.com", Set.of());

        testUserEventEntity = new UserEventEntity(
                new ObjectId(),
                "testUser",
                "eventTest",
                "Sample message",
                List.of("recipientId1", "recipientId2"),
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        testUserEventDTO = new UserEventDTO(
                null,
                "eventTest",
                "testUser",
                "Sample message",
                List.of("recipientId1", "recipientId2"),
                "123456789",
                "test@example.com",
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }

    @Test
    @DisplayName("Удаляет все события и возвращает кол-во удаленных записей")
    void deleteAllUserEventsReturnCountOfDeletedEvents() {
        when(userEventMongoRepository.count()).thenReturn(5L);
        doNothing().when(userEventMongoRepository).deleteAll();

        long deleteCount = userEventService.deleteAll();

        verify(userEventMongoRepository, times(1)).deleteAll();
        assertEquals(5L, deleteCount);
    }

    @Test
    @DisplayName("Сохраняет все события")
    void saveUserEventTest() {
        // Инициализация тестовых данных с правильными параметрами
        UserEventDTO testUserEventDTO = new UserEventDTO(
                null,
                "eventType",
                "testUser",
                "Sample message",
                List.of("recipientId1", "recipientId2"),
                "123456789",
                "test@example.com",
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        UserEventEntity testUserEventEntity = new UserEventEntity(
                new ObjectId(),
                "testUser",
                "eventType",
                "Sample message",
                List.of("recipientId1", "recipientId2"),
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        UserDTO testUserDTO = new UserDTO(
                1L,
                "testUser",
                "123456789",
                "email@example.com",
                Set.of()
        );

        // Настройка моков
        when(userEventMongoRepository.save(any(UserEventEntity.class))).thenReturn(testUserEventEntity);
        when(userServiceClient.findUserByUsername(anyString())).thenReturn(testUserDTO);

        // Выполнение тестируемого метода
        ArgumentCaptor<UserEventEntity> userEventEntityCaptor = ArgumentCaptor.forClass(UserEventEntity.class);
        UserEventDTO result = userEventService.save(testUserEventDTO);

        // Проверка вызова методов и захваченных значений
        verify(userEventMongoRepository).save(userEventEntityCaptor.capture());
        UserEventEntity capturedEntity = userEventEntityCaptor.getValue();

        // Отладочные выводы
        System.out.println("Captured Entity Username: " + capturedEntity.getUsername());
        System.out.println("Captured Entity EventType: " + capturedEntity.getEventType());

        assertNotNull(capturedEntity);
        assertEquals(testUserEventDTO.username(), capturedEntity.getUsername());
        assertEquals(testUserEventDTO.eventType(), capturedEntity.getEventType());

        assertNotNull(result);
        assertEquals(testUserEventEntity.getId().toHexString(), result.id());
        assertEquals(testUserEventEntity.getUsername(), result.username());

        // Убеждаемся, что был вызван метод для получения пользователя
        verify(userServiceClient, times(1)).findUserByUsername(testUserEventDTO.username());
    }

    @Test
    @DisplayName("Поиск событий по ID")
    void findOneUserEventById() {
        when(userEventMongoRepository.findById(any(ObjectId.class)))
                .thenReturn(java.util.Optional.ofNullable(testUserEventEntity));
        when(userServiceClient.findUserByUsername(anyString())).thenReturn(testUserDTO);

        UserEventDTO result = userEventService.findOne(testUserEventEntity.getId().toHexString());

        assertNotNull(result);
        assertEquals(testUserEventEntity.getId().toHexString(), result.id());
    }

    @Test
    @DisplayName("Поиск всех событий")
    void findAllUserEvents() {
        when(userServiceClient.findUserByUsername(anyString())).thenReturn(testUserDTO);
        when(userEventMongoRepository.findAll()).thenReturn(List.of(testUserEventEntity));

        List<UserEventDTO> result = userEventService.findAll();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testUserEventEntity.getUsername(), result.get(0).username());
    }

    // Негативные тесты

    @Test
    @DisplayName("Ошибка при удалении всех событий, если ничего не найдено")
    void deleteAllUserEventsWhenNoneExist() {
        when(userEventMongoRepository.count()).thenReturn(0L);
        doNothing().when(userEventMongoRepository).deleteAll();

        long deleteCount = userEventService.deleteAll();

        verify(userEventMongoRepository, times(1)).deleteAll();
        assertEquals(0L, deleteCount);
    }

    @Test
    @DisplayName("Ошибка при сохранении события с некорректными данными")
    void saveInvalidUserEventTest() {
        when(userServiceClient.findUserByUsername(anyString()))
                .thenThrow(new IllegalArgumentException("Некорректное имя пользователя"));

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () ->
                userEventService.save(testUserEventDTO)
        );

        assertEquals("Некорректное имя пользователя", thrown.getMessage());
    }

    @Test
    @DisplayName("Поиск события по несуществующему ID")
    void findOneUserEventByInvalidId() {
        ObjectId invalidId = new ObjectId();
        when(userEventMongoRepository.findById(invalidId)).thenReturn(java.util.Optional.empty());
        String invalidIdStr = invalidId.toHexString();
        ResponseStatusException thrown = assertThrows(ResponseStatusException.class, () ->
                userEventService.findOne(invalidIdStr));

        assertEquals(HttpStatus.NOT_FOUND, thrown.getStatusCode());
        assertEquals("User event not found: " + invalidId.toHexString(), thrown.getReason());
    }

    // Эксепшен тесты
    @Test
    @DisplayName("Ошибка при удалении всех событий из-за внутренней ошибки")
    void deleteAllUserEventsExceptionTest() {
        doThrow(new RuntimeException("Ошибка при удалении событий")).when(userEventMongoRepository).deleteAll();

        RuntimeException thrown = assertThrows(RuntimeException.class, () ->
                userEventService.deleteAll());

        assertEquals("Ошибка при удалении событий", thrown.getMessage());
    }

    @Test
    @DisplayName("Ошибка при сохранении события из-за внутренней ошибки базы данных")
    void saveUserEventExceptionTest() {
        when(userServiceClient.findUserByUsername(anyString())).thenReturn(testUserDTO);
        when(userEventMongoRepository.save(any(UserEventEntity.class)))
                .thenThrow(new RuntimeException("Ошибка базы данных при сохранении события"));

        RuntimeException thrown = assertThrows(RuntimeException.class, () ->
                userEventService.save(testUserEventDTO));

        assertEquals("Ошибка базы данных при сохранении события", thrown.getMessage());
    }
}
