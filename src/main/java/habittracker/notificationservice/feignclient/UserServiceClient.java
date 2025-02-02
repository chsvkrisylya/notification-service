package habittracker.notificationservice.feignclient;

import habittracker.notificationservice.dto.UserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "userServiceClient", url = "http://localhost:57870/testNotifications/api/users")
public interface UserServiceClient {
    @GetMapping("/username/{username}")
    UserDTO findUserByUsername(@PathVariable String username);
}

