package habittracker.notificationservice.service;

import habittracker.notificationservice.dto.UserEventDTO;
import java.util.List;

public interface UserEventService {

    UserEventDTO save(UserEventDTO userEventDTO);

    List<UserEventDTO> findAll();

    UserEventDTO findOne(String id);

    long deleteAll();
}
