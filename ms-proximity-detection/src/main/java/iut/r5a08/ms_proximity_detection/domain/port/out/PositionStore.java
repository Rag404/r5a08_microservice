package iut.r5a08.ms_proximity_detection.domain.port.out;

import java.util.Optional;

import iut.r5a08.ms_proximity_detection.domain.model.Position;

/** Port secondaire : dernières positions connues des utilisateurs. */
public interface PositionStore {

	void save(Position position);

	Optional<Position> lastKnown(String userId);
}
