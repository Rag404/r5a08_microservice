package iut.r5a08.ms_user.mapper;

import iut.r5a08.ms_user.dto.UserRequestDTO;
import iut.r5a08.ms_user.dto.UserResponseDTO;
import iut.r5a08.ms_user.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User map(UserRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        return new User(
                dto.firstName(),
                dto.lastName(),
                dto.email(),
                dto.password()
        );
    }

    public UserResponseDTO map(User entity) {
        if (entity == null) {
            return null;
        }
        return new UserResponseDTO(
                entity.getId(),
                entity.getFirstName(),
                entity.getLastName(),
                entity.getEmail()
        );
    }
}