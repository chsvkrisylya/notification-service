package habittracker.notificationservice.unit.test.service;

import habittracker.notificationservice.dto.UserDTO;
import habittracker.notificationservice.dto.UserEventDTO;
import habittracker.notificationservice.exception.EntityNotFoundException;
import habittracker.notificationservice.feignclient.UserServiceClient;
import habittracker.notificationservice.model.UserEventEntity;
import habittracker.notificationservice.repository.UserEventMongoRepository;
import habittracker.notificationservice.service.MailNotificationService;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class UserEventServiceUnitTest {

    @Mock
    private UserEventMongoRepository userEventMongoRepository;

    @Mock
    private UserServiceClient userServiceClient;

    @Mock
    private TelegramNotificationService telegramNotificationService;

    @Mock
    private MailNotificationService mailNotificationService;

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
        assertThat(deleteCount).isEqualTo(5L);
    }

    @Test
    @DisplayName("Сохраняет все события")
    void saveUserEventTest() {
        // Инициализация тестовых данных с правильными параметрами
        UserEventDTO userEventDTO = new UserEventDTO(
                null,
                "eventType",
                "testUser ",
                "Sample message",
                List.of("recipientId1", "recipientId2"),
                "123456789",
                "test@example.com",
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        UserEventEntity userEventEntity = new UserEventEntity(
                new ObjectId(),
                "testUser ",
                "eventType",
                "Sample message",
                List.of("recipientId1", "recipientId2"),
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        UserDTO userDTO = new UserDTO(
                1L,
                "testUser ",
                "123456789",
                "email@example.com",
                Set.of()
        );

        // Настройка моков
        when(userEventMongoRepository.save(any(UserEventEntity.class))).thenReturn(userEventEntity);
        when(userServiceClient.findUserByUsername(anyString())).thenReturn(userDTO);

        // Выполнение тестируемого метода
        ArgumentCaptor<UserEventEntity> userEventEntityCaptor = ArgumentCaptor.forClass(UserEventEntity.class);
        UserEventDTO result = userEventService.save(userEventDTO);

        // Проверка вызова методов и захваченных значений
        verify(userEventMongoRepository).save(userEventEntityCaptor.capture());
        UserEventEntity capturedEntity = userEventEntityCaptor.getValue();

        // Отладочные выводы
        System.out.println("Captured Entity Username: " + capturedEntity.getUsername());
        System.out.println("Captured Entity EventType: " + capturedEntity.getEventType());

        assertThat(capturedEntity).isNotNull();
        assertThat(capturedEntity.getUsername()).isEqualTo(userEventDTO.username());
        assertThat(capturedEntity.getEventType()).isEqualTo(userEventDTO.eventType());

        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(userEventEntity.getId().toHexString());
        assertThat(result.username()).isEqualTo(userEventEntity.getUsername());

        // Убеждаемся, что был вызван метод для получения пользователя
        verify(userServiceClient, times(1)).findUserByUsername(userEventDTO.username());
    }

    @Test
    @DisplayName("Поиск событий по ID")
    void findOneUserEventById() {
        when(userEventMongoRepository.findById(any(ObjectId.class)))
                .thenReturn(java.util.Optional.ofNullable(testUserEventEntity));
        when(userServiceClient.findUserByUsername(anyString())).thenReturn(testUserDTO);

        UserEventDTO result = userEventService.findOne(testUserEventEntity.getId().toHexString());

        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(testUserEventEntity.getId().toHexString());
    }

    @Test
    @DisplayName("Поиск всех событий")
    void findAllUserEvents() {
        when(userServiceClient.findUserByUsername(anyString())).thenReturn(testUserDTO);
        when(userEventMongoRepository.findAll()).thenReturn(List.of(testUserEventEntity));

        List<UserEventDTO> result = userEventService.findAll();

        assertThat(result).isNotNull().hasSize(1);
        assertThat(result.get(0).username()).isEqualTo(testUserEventEntity.getUsername());
    }

    // Негативные тесты

    @Test
    @DisplayName("Ошибка при удалении всех событий, если ничего не найдено")
    void deleteAllUserEventsWhenNoneExist() {
        when(userEventMongoRepository.count()).thenReturn(0L);
        doNothing().when(userEventMongoRepository).deleteAll();

        long deleteCount = userEventService.deleteAll();

        verify(userEventMongoRepository, times(1)).deleteAll();
        assertThat(deleteCount).isZero();
    }

    @Test
    @DisplayName("Ошибка при сохранении события с некорректными данными")
    void saveInvalidUserEventTest() {
        when(userServiceClient.findUserByUsername(anyString()))
                .thenThrow(new IllegalArgumentException("Некорректное имя пользователя"));

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () ->
                userEventService.save(testUserEventDTO)
        );

        assertThat(thrown).hasMessage("Некорректное имя пользователя");
    }

    @Test
    @DisplayName("Поиск события по несуществующему ID")
    void findOneUserEventByInvalidId() {
        ObjectId invalidId = new ObjectId();
        when(userEventMongoRepository.findById(invalidId)).thenReturn(java.util.Optional.empty());
        String invalidIdStr = invalidId.toHexString();
        EntityNotFoundException thrown = assertThrows(EntityNotFoundException.class, () ->
                userEventService.findOne(invalidIdStr));
        assertThat(thrown).isInstanceOf(EntityNotFoundException.class);
    }

    // Эксепшен тесты
    @Test
    @DisplayName("Ошибка при удалении всех событий из-за внутренней ошибки")
    void deleteAllUserEventsExceptionTest() {
        doThrow(new RuntimeException("Ошибка при удалении событий")).when(userEventMongoRepository).deleteAll();

        RuntimeException thrown = assertThrows(RuntimeException.class, () ->
                userEventService.deleteAll());

        assertThat(thrown).hasMessage("Ошибка при удалении событий");
    }

    @Test
    @DisplayName("Ошибка при сохранении события из-за внутренней ошибки базы данных")
    void saveUserEventExceptionTest() {
        when(userServiceClient.findUserByUsername(anyString())).thenReturn(testUserDTO);
        when(userEventMongoRepository.save(any(UserEventEntity.class)))
                .thenThrow(new RuntimeException("Ошибка базы данных при сохранении события"));

        RuntimeException thrown = assertThrows(RuntimeException.class, () ->
                userEventService.save(testUserEventDTO));

        assertThat(thrown).hasMessage("Ошибка базы данных при сохранении события");
    }
}
