package iut.r5a08.ms_proximity_detection.adapters.out.memory;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import iut.r5a08.ms_proximity_detection.domain.model.Position;
import iut.r5a08.ms_proximity_detection.domain.port.out.PositionStore;

/** Adaptateur secondaire : dernières positions connues, conservées en mémoire. */
@Component
public class InMemoryPositionStore implements PositionStore {

	private final Map<String, Position> lastKnownPositions = new ConcurrentHashMap<>();

	@Override
	public void save(Position position) {
		lastKnownPositions.put(position.userId(), position);
	}

	@Override
	public Optional<Position> lastKnown(String userId) {
		return Optional.ofNullable(lastKnownPositions.get(userId));
	}
}
