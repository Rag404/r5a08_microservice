package iut.r5a08.ms_proximity_detection.domain.model;

import java.time.Instant;

/**
 * Violation d'une règle d'éloignement.
 *
 * @param distance  distance mesurée en mètres, arrondie au décimètre
 * @param threshold distance minimale à respecter en mètres
 * @param timestamp instant de la détection
 */
public record Violation(
		String userId,
		String otherUserId,
		double distance,
		double threshold,
		Instant timestamp) {

	public static Violation of(ProximityRule rule, double distanceMeters, Instant detectedAt) {
		return new Violation(rule.userId(), rule.otherUserId(),
				Math.round(distanceMeters * 10) / 10.0, rule.threshold(), detectedAt);
	}
}
