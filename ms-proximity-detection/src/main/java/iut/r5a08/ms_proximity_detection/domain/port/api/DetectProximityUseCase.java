package iut.r5a08.ms_proximity_detection.domain.port.api;

import iut.r5a08.ms_proximity_detection.domain.model.Position;

/**
 * Port primaire : signaler une nouvelle position au domaine, qui détecte
 * et publie les violations qu'elle provoque.
 */
public interface DetectProximityUseCase {

	void onPositionUpdated(Position position);
}
