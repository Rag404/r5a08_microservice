package iut.r5a08.ms_proximity_detection.service;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import iut.r5a08.ms_proximity_detection.event.LocationUpdatedEvent;

/**
 * Dernières positions connues des utilisateurs, conservées en mémoire.
 */
@Component
public class LocationStore {

	private final Map<String, LocationUpdatedEvent> lastKnownPositions = new ConcurrentHashMap<>();

	/**
	 * Enregistre la position si elle est plus récente que celle déjà connue
	 * (un message arrivé en retard n'écrase pas une position plus récente).
	 *
	 * @return true si la position a été prise en compte
	 */
	public boolean update(LocationUpdatedEvent location) {
		LocationUpdatedEvent stored = lastKnownPositions.merge(location.userId(), location,
				(current, incoming) -> isNewer(incoming, current) ? incoming : current);
		return stored == location;
	}

	public Optional<LocationUpdatedEvent> get(String userId) {
		return Optional.ofNullable(lastKnownPositions.get(userId));
	}

	private static boolean isNewer(LocationUpdatedEvent incoming, LocationUpdatedEvent current) {
		if (incoming.timestamp() == null || current.timestamp() == null) {
			return true;
		}
		return !incoming.timestamp().isBefore(current.timestamp());
	}
}