package iut.r5a08.ms_proximity_detection.domain.model;

import java.util.Objects;

/**
 * Règle d'éloignement : {@code userId} doit rester à au moins {@code threshold}
 * mètres de {@code otherUserId}.
 *
 * @param threshold distance minimale en mètres, null si aucun seuil n'est défini
 */
public record ProximityRule(String userId, String otherUserId, Double threshold) {

	public ProximityRule {
		Objects.requireNonNull(userId, "userId");
		Objects.requireNonNull(otherUserId, "otherUserId");
	}

	public boolean hasThreshold() {
		return threshold != null;
	}

	/** Une violation existe si la distance est strictement inférieure au seuil. */
	public boolean isViolatedAt(double distanceMeters) {
		return hasThreshold() && distanceMeters < threshold;
	}
}
