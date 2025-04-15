package habittracker.notificationservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import habittracker.notificationservice.bot.MyTelegramBot;
import habittracker.notificationservice.dto.UpdateDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.io.IOException;

@RestController
public class WebhookController {

    private static final Logger LOGGER = LoggerFactory.getLogger(WebhookController.class);
    private final MyTelegramBot myTelegramBot;
    private final ObjectMapper objectMapper;

    public WebhookController(MyTelegramBot myTelegramBot, ObjectMapper objectMapper) {
        this.myTelegramBot = myTelegramBot;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/webhook")
    @Operation(summary = "Handle Telegram webhook", description = "Processes incoming updates from Telegram.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Update processed successfully"),
            @ApiResponse(responseCode = "400", description = "Bad Request: Invalid input data"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public void onUpdateReceived(@RequestBody String rawUpdate) {

        if (rawUpdate == null || rawUpdate.trim().isEmpty()) {
            LOGGER.error("Received null or empty rawUpdate");
            return;
        }

        if (!rawUpdate.trim().startsWith("{")) {
            LOGGER.error("Invalid JSON format: {}", rawUpdate);
            return;
        }
        LOGGER.info("rawUpdate received: {}", rawUpdate);
        try {
            UpdateDTO update = objectMapper.readValue(rawUpdate, UpdateDTO.class);
            LOGGER.info("Deserialized update: {}", update);

            if (update.hasMessage()) {
                handleMessage(update.getMessage());
            } else {
                LOGGER.warn("Unsupported update type: {}", update);
            }
        } catch (IOException e) {
            LOGGER.error("Error deserializing update", e);
        }
    }

    private void handleMessage(Message message) {
        if (message == null) {
            LOGGER.warn("Received null message");
            return;
        }
        LOGGER.info("Processing message: {}", message);
        if (message.hasText()) {
            String messageText = message.getText();
            long chatId = message.getChatId();

            SendMessage response = new SendMessage();
            response.setChatId(String.valueOf(chatId));
            response.setText("Вы сказали: " + messageText);

            try {
                myTelegramBot.execute(response);
                LOGGER.info("Message sent to chatId: {}", chatId);
            } catch (TelegramApiException e) {
                LOGGER.error("Error sending message", e);
            }
        } else {
            LOGGER.warn("Message has no text: {}", message);
        }
    }
}
