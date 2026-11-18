package iut.r5a08.ms_location.dto;

import java.time.Instant;

public record LocationResponseDTO(
        Long id,
        Long userId,
        double latitude,
        double longitude,
        Instant timestamp
) {}