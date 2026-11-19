package iut.r5a08.ms_notification.event;

import java.time.Instant;

/**
 * Message consommé sur le topic {@code proximity.violation.detected}, publié par MS-Proximity-Detection.
 * <pre>
 * { "userId": "123", "otherUserId": "456", "distance": 85, "threshold": 100, "timestamp": "2026-01-10T10:15:31Z" }
 * </pre>
 */
public record ProximityViolationEvent(
		String userId,
		String otherUserId,
		double distance,
		double threshold,
		Instant timestamp) {
}
