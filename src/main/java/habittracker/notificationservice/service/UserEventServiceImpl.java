package habittracker.notificationservice.service;

import habittracker.notificationservice.dto.UserDTO;
import habittracker.notificationservice.dto.UserEventDTO;
import habittracker.notificationservice.exception.EntityNotFoundException;
import habittracker.notificationservice.feignclient.UserServiceClient;
import habittracker.notificationservice.model.UserEventEntity;
import habittracker.notificationservice.repository.UserEventMongoRepository;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.List;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Service
public class UserEventServiceImpl implements UserEventService {
    private static final Logger LOGGER = LoggerFactory.getLogger(UserEventServiceImpl.class);
    private final UserEventMongoRepository userEventMongoRepository;
    private final UserServiceClient userServiceClient;
    private final TelegramNotificationService telegramNotificationService;
    private final MailNotificationService mailNotificationService;

    public UserEventServiceImpl(UserEventMongoRepository userEventMongoRepository,
                                UserServiceClient userServiceClient,
                                TelegramNotificationService telegramNotificationService,
                                MailNotificationService mailNotificationService) {
        this.userEventMongoRepository = userEventMongoRepository;
        this.userServiceClient = userServiceClient;
        this.telegramNotificationService = telegramNotificationService;
        this.mailNotificationService = mailNotificationService;
    }

    @Override
    public UserEventDTO save(UserEventDTO userEventDTO) {
        LOGGER.info("Saving user event for username: {}", userEventDTO.username());

        // 1. Получаем пользователя
        UserDTO userDTO = getUser(userEventDTO.username());

        // 2. Сохраняем событие в базу данных
        UserEventEntity userEventEntity = userEventMongoRepository.save(userEventDTO.toUserEventEntity());
        LOGGER.info("User event saved with id: {}", userEventEntity.getId());

        // 3. Отправляем уведомления (Telegram и почта)
        try {
            // Отправка уведомления в Telegram
            if (telegramNotificationService != null) {
                try {
                    telegramNotificationService.sendUserCreatedNotification(userEventDTO);
                    LOGGER.info("Telegram notification sent successfully.");
                } catch (TelegramApiException e) {
                    LOGGER.error("Failed to send Telegram notification: {}", e.getMessage());
                    // Логируем ошибку, но не прерываем выполнение
                }
            }

            // Отправка уведомления по почте
            if (mailNotificationService != null) {
                try {
                    mailNotificationService.sendUserCreatedNotification(userEventDTO);
                    LOGGER.info("Mail notification sent successfully.");
                } catch (Exception e) {
                    LOGGER.error("Failed to send Mail notification: {}", e.getMessage());
                    // Логируем ошибку, но не прерываем выполнение
                }
            }

        } catch (Exception e) {
            // Если произошла какая-либо другая ошибка, выбрасываем исключение
            LOGGER.error("Unexpected error while sending notifications: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to process notifications", e);
        }

        // 4. Возвращаем DTO на основе сохраненной сущности
        return UserEventDTO.fromEntity(userEventEntity, userDTO);
    }

    @Override
    public List<UserEventDTO> findAll() {
        List<UserEventDTO> userEvents = userEventMongoRepository.findAll().stream()
                .map(e -> UserEventDTO.fromEntity(e, getUser(e.getUsername())))
                .toList();
        LOGGER.info("Found {} user events.", userEvents.size());
        return userEvents;
    }

    @Override
    public UserEventDTO findOne(String id) {
        LOGGER.info("Searching for user event with id: {}", id);
        UserEventEntity userEventEntity = userEventMongoRepository.findById(new ObjectId(id))
                .orElseThrow(() -> new EntityNotFoundException(id));
        UserDTO userDTO = getUser(userEventEntity.getUsername());
        LOGGER.info("User event found with id: {}", id);
        return UserEventDTO.fromEntity(userEventEntity, userDTO);
    }

    @Override
    public long deleteAll() {
        LOGGER.warn("Deleting all user events.");
        long count = userEventMongoRepository.count();
        userEventMongoRepository.deleteAll();
        LOGGER.info("Deleted {} user events.", count);
        return count;
    }

    private UserDTO getUser(String username) {
        LOGGER.info("Fetching user with username: {}", username);
        UserDTO userDTO = userServiceClient.findUserByUsername(username);
        if (userDTO == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + username);
        }
        LOGGER.info("User found: {}", username);
        return userDTO;
    }
}
