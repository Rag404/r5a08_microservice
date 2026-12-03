package iut.r5a08.ms_proximity_detection.domain.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import iut.r5a08.ms_proximity_detection.domain.model.Position;
import iut.r5a08.ms_proximity_detection.domain.port.spi.PositionStore;

final class FakePositionStore implements PositionStore {

	private final Map<String, Position> positions = new HashMap<>();

	@Override
	public void save(Position position) {
		positions.put(position.userId(), position);
	}

	@Override
	public Optional<Position> lastKnown(String userId) {
		return Optional.ofNullable(positions.get(userId));
	}
}
