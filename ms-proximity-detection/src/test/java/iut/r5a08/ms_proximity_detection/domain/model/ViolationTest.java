package iut.r5a08.ms_proximity_detection.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;

import org.junit.jupiter.api.Test;

class ViolationTest {

	@Test
	void reprendLaRegleEtArronditLaDistanceAuDecimetre() {
		Instant now = Instant.parse("2026-01-10T10:15:31Z");

		Violation violation = Violation.of(new ProximityRule("123", "456", 100.0), 85.4567, now);

		assertEquals(new Violation("123", "456", 85.5, 100.0, now), violation);
	}
}
