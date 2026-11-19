package iut.r5a08.ms_proximity_detection.event;

import java.time.Instant;

/**
 * Événement métier publié sur le topic {@code proximity.violation.detected}
 * lorsque deux utilisateurs soumis à une règle d'éloignement sont trop proches.
 */
public record ProximityViolationEvent(
		String userId,
		String otherUserId,
		double distanceMeters,
		double minDistanceMeters,
		Position userPosition,
		Position otherUserPosition,
		Instant detectedAt) {

	public record Position(double latitude, double longitude, Instant timestamp) {

		public static Position of(LocationUpdatedEvent location) {
			return new Position(location.latitude(), location.longitude(), location.timestamp());
		}
	}
}