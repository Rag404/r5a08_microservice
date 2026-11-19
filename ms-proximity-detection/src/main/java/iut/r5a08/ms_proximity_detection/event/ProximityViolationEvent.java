package iut.r5a08.ms_proximity_detection.event;

import java.time.Instant;

/**
 * Événement métier publié sur le topic {@code proximity.violation.detected}
 * lorsque deux utilisateurs soumis à une règle d'éloignement sont trop proches.
 * <pre>
 * { "userId": "123", "otherUserId": "456", "distance": 85, "threshold": 100, "timestamp": "2026-01-10T10:15:31Z" }
 * </pre>
 *
 * @param distance  distance mesurée en mètres
 * @param threshold distance minimale à respecter en mètres
 * @param timestamp instant de la détection
 */
public record ProximityViolationEvent(
		String userId,
		String otherUserId,
		double distance,
		double threshold,
		Instant timestamp) {
}
