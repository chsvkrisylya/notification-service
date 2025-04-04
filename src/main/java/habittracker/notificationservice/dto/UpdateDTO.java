package habittracker.notificationservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import org.telegram.telegrambots.meta.api.objects.Message;
//Десериализации JSON-обновлений от Telegram в удобный объект
@Setter
@Getter
public class UpdateDTO {

    @JsonProperty("update_id")
    private Integer updateId;

    @JsonProperty("message")
    private Message message;

    public boolean hasMessage() {
        return message != null;
    }

    @Override
    public String toString() {
        return "UpdateDTO{"
                + "updateId=" + updateId
                + ", message=" + message
                + '}';
    }
}
