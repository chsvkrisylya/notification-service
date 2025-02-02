package habittracker.notificationservice.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Service
public class TriggerService {

    private final TelegramNotificationService telegramNotificationService;

    public TriggerService(TelegramNotificationService telegramNotificationService) {
        this.telegramNotificationService = telegramNotificationService;
    }

    // Метод для обработки события назначения задачи
    public void onTaskAssigned(String taskId, String chatId) {
        String message = "Новая задача назначена: " + taskId;
        sendNotification(message, chatId);
    }

    // Метод для обработки обновления статуса
    public void onStatusUpdated(String status, String chatId) {
        String message = "Статус обновлён: " + status;
        sendNotification(message, chatId);
    }

    // Метод для отправки ежедневного отчета
    @Scheduled(cron = "0 0 9 * * ?") // Каждый день в 9 утра
    public void sendDailyReport() {
        String message = "Ежедневный отчет готов!";
        sendNotification(message, "default_chat_id");
    }

    // Метод для отправки еженедельного отчета
    @Scheduled(cron = "0 0 9 * * MON") // Каждый понедельник в 9 утра
    public void sendWeeklyReport() {
        String message = "Еженедельный отчет готов!";
        sendNotification(message, "default_chat_id");
    }

    // Метод для отправки произвольных уведомлений
    public void sendCustomNotification(String message, String chatId) {
        sendNotification(message, chatId);
    }

    // Вспомогательный метод для отправки уведомлений
    private void sendNotification(String message, String chatId) {
        try {
            telegramNotificationService.sendNotification(message, chatId);
        } catch (TelegramApiException e) {
            // Обработка ошибки
            e.printStackTrace();
        }
    }
}
