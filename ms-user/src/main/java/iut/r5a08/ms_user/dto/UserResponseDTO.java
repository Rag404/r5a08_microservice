package iut.r5a08.ms_user.dto;

public record UserResponseDTO(
        Long id,
        String firstName,
        String lastName,
        String email
) {}
