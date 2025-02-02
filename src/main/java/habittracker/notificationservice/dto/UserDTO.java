package habittracker.notificationservice.dto;

import java.util.Set;

public record UserDTO(
        Long id,
        String username,
        String phoneNumber,
        String email,
        Set<RoleDTO> roles) {
}
