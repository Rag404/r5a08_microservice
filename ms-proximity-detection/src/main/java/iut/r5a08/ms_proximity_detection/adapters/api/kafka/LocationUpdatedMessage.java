package iut.r5a08.ms_proximity_detection.adapters.api.kafka;

import java.time.Instant;

import iut.r5a08.ms_proximity_detection.domain.model.Position;

/**
 * DTO du message consommé sur le topic {@code user.location.updated}.
 * <pre>
 * { "userId": "123", "latitude": 47.2184, "longitude": -1.5536, "timestamp": "2026-01-10T10:15:30Z" }
 * </pre>
 */
public record LocationUpdatedMessage(
		String userId,
		double latitude,
		double longitude,
		Instant timestamp) {

	Position toPosition() {
		return new Position(userId, latitude, longitude, timestamp);
	}
}
