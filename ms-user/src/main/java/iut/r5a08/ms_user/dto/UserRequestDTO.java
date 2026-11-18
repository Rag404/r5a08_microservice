package iut.r5a08.ms_user.dto;

public record UserRequestDTO(
        String firstName,
        String lastName,
        String email,
        String password
) {}