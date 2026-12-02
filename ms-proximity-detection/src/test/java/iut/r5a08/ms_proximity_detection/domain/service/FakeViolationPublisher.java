package iut.r5a08.ms_proximity_detection.domain.service;

import java.util.ArrayList;
import java.util.List;

import iut.r5a08.ms_proximity_detection.domain.model.Violation;
import iut.r5a08.ms_proximity_detection.domain.port.spi.ViolationPublisher;

final class FakeViolationPublisher implements ViolationPublisher {

	private final List<Violation> violations = new ArrayList<>();

	@Override
	public void publish(Violation violation) {
		violations.add(violation);
	}

	List<Violation> violations() {
		return List.copyOf(violations);
	}
}
