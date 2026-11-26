package iut.r5a08.ms_proximity_detection.domain.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Position GPS d'un utilisateur à un instant donné.
 *
 * @param timestamp instant de la mesure (peut être null si inconnu)
 */
public record Position(String userId, double latitude, double longitude, Instant timestamp) {

	private static final double EARTH_RADIUS_METERS = 6_371_000;

	public Position {
		Objects.requireNonNull(userId, "userId");
	}

	/** @return la distance en mètres jusqu'à {@code other} (formule de haversine) */
	public double distanceTo(Position other) {
		double dLat = Math.toRadians(other.latitude - latitude);
		double dLon = Math.toRadians(other.longitude - longitude);
		double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
				+ Math.cos(Math.toRadians(latitude)) * Math.cos(Math.toRadians(other.latitude))
				* Math.sin(dLon / 2) * Math.sin(dLon / 2);
		double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
		return EARTH_RADIUS_METERS * c;
	}

	/**
	 * Une position plus ancienne que la dernière connue est ignorée
	 * (un message arrivé en retard n'écrase pas une position plus récente).
	 * Sans horodatage, on ne peut pas comparer : la nouvelle position l'emporte.
	 */
	public boolean isOlderThan(Position current) {
		if (timestamp == null || current.timestamp == null) {
			return false;
		}
		return timestamp.isBefore(current.timestamp);
	}
}
