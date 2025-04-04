package habittracker.notificationservice.integration.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import habittracker.notificationservice.NotificationServiceApplication;
import habittracker.notificationservice.bot.MyTelegramBot;
import habittracker.notificationservice.dto.UpdateDTO;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;

import static org.mockito.Mockito.argThat;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.assertj.core.api.Assertions.assertThat;

@RunWith(SpringRunner.class)
@SpringBootTest(
        classes = NotificationServiceApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("local")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class WebhookControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MyTelegramBot myTelegramBot;

    @Test
    void testOnUpdateReceivedWithValidMessage() throws Exception {

        // Мокируем вызов execute для SendMessage
        when(myTelegramBot.execute(any(SendMessage.class))).thenReturn(null);

        String jsonUpdate = """
                {
                    "update_id": 12345,
                    "message": {
                        "message_id": 1,
                        "from": {
                            "id": 123,
                            "first_name": "Test",
                            "is_bot": false
                        },
                        "chat": {
                            "id": 123456789,
                            "type": "private"
                        },
                        "date": 1645637200,
                        "text": "Привет"
                    }
                }""";

        mockMvc.perform(post("/webhook")
                        .content(jsonUpdate)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(myTelegramBot, timeout(5000)).execute(argThat((SendMessage message) ->
                message.getChatId().equals("123456789")
                        && message.getText().contains("Вы сказали: Привет")));
    }

    @Test
    void testOnUpdateReceivedWithoutMessage() throws Exception {

        String jsonUpdate = """
                {
                    "update_id": 12345,
                    "message": {
                        "message_id": 1,
                        "chat": {
                            "id": 1,
                            "type": "private"
                        }
                    }
                }""";

        mockMvc.perform(post("/webhook")
                        .content(jsonUpdate)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(myTelegramBot, never()).execute(any(SendMessage.class));
    }

    @Test
    void testUpdateDeserialization() throws Exception {
        String jsonUpdate = """
                {
                    "update_id": 12345,
                    "message": {
                        "message_id": 1,
                        "from": {
                            "id": 123,
                            "first_name": "Test",
                            "is_bot": false
                        },
                        "chat": {
                            "id": 123456789,
                            "type": "private"
                        },
                        "date": 1645637200,
                        "text": "Привет"
                    }
                }""";

        ObjectMapper mapper = new ObjectMapper();
        UpdateDTO updateDTO = mapper.readValue(jsonUpdate, UpdateDTO.class);

        assertThat(updateDTO).isNotNull();
        assertThat(updateDTO.getUpdateId()).isEqualTo(12345);
        assertThat(updateDTO.getMessage()).isNotNull();
        assertThat(updateDTO.getMessage().getMessageId()).isEqualTo(1);
        assertThat(updateDTO.getMessage().getFrom().getId()).isEqualTo(123);
        assertThat(updateDTO.getMessage().getFrom().getFirstName()).isEqualTo("Test");
        assertThat(updateDTO.getMessage().getFrom().getIsBot()).isFalse();
        assertThat(updateDTO.getMessage().getChat().getId()).isEqualTo(123456789);
        assertThat(updateDTO.getMessage().getChat().getType()).isEqualTo("private");
        assertThat(updateDTO.getMessage().getDate()).isEqualTo(1645637200);
        assertThat(updateDTO.getMessage().getText()).isEqualTo("Привет");
    }
}