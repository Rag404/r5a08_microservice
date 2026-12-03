package iut.r5a08.ms_proximity_detection.config;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.util.List;

import org.junit.jupiter.api.Test;

import iut.r5a08.ms_proximity_detection.adapters.spi.memory.InMemoryPositionStore;
import iut.r5a08.ms_proximity_detection.domain.service.ProximityDetector;

class DomainConfigTest {

	@Test
	void construitProximityDetectorAvecLesAdaptateursFournis() {
		var useCase = new DomainConfig().detectProximity(
				userId -> List.of(), new InMemoryPositionStore(), violation -> { });

		assertInstanceOf(ProximityDetector.class, useCase);
	}
}
