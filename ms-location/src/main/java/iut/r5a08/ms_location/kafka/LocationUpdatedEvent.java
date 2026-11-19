package iut.r5a08.ms_location.kafka;

import java.time.Instant;

/**
 * Message publié sur le topic {@code user.location.updated}.
 * <pre>
 * { "userId": "123", "latitude": 47.2184, "longitude": -1.5536, "timestamp": "2026-01-10T10:15:30Z" }
 * </pre>
 */
public record LocationUpdatedEvent(
        String userId,
        double latitude,
        double longitude,
        Instant timestamp
) {}
