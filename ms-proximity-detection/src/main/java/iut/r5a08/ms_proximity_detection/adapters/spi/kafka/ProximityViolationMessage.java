package iut.r5a08.ms_proximity_detection.adapters.spi.kafka;

import java.time.Instant;

import iut.r5a08.ms_proximity_detection.domain.model.Violation;

/**
 * DTO du message publié sur le topic {@code proximity.violation.detected}.
 * <pre>
 * { "userId": "123", "otherUserId": "456", "distance": 85, "threshold": 100, "timestamp": "2026-01-10T10:15:31Z" }
 * </pre>
 */
public record ProximityViolationMessage(
		String userId,
		String otherUserId,
		double distance,
		double threshold,
		Instant timestamp) {

	static ProximityViolationMessage from(Violation violation) {
		return new ProximityViolationMessage(violation.userId(), violation.otherUserId(),
				violation.distance(), violation.threshold(), violation.timestamp());
	}
}
