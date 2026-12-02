package iut.r5a08.ms_proximity_detection.domain.port.spi;

import iut.r5a08.ms_proximity_detection.domain.model.Violation;

/** Port secondaire : signaler une violation détectée. */
public interface ViolationPublisher {

	void publish(Violation violation);
}
