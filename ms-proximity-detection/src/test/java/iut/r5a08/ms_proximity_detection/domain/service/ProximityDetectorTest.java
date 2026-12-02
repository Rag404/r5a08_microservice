package iut.r5a08.ms_proximity_detection.domain.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import iut.r5a08.ms_proximity_detection.adapters.spi.memory.InMemoryPositionStore;
import iut.r5a08.ms_proximity_detection.domain.model.Position;
import iut.r5a08.ms_proximity_detection.domain.model.ProximityRule;
import iut.r5a08.ms_proximity_detection.domain.model.Violation;

/**
 * Tests de ProximityDetector avec des doublures écrites à la main.
 */
class ProximityDetectorTest {

	private FakeProximityRules rules;
	private FakeViolationPublisher publisher;
	private ProximityDetector detector;

	@BeforeEach
	void setUp() {
		rules = new FakeProximityRules();
		publisher = new FakeViolationPublisher();
		detector = new ProximityDetector(rules, new InMemoryPositionStore(), publisher);
	}

	private void givenRule(String userId, String otherUserId, Double threshold) {
		rules.addRule(new ProximityRule(userId, otherUserId, threshold));
	}

	private static Position position(String userId, double lat, double lon, String timestamp) {
		return new Position(userId, lat, lon, Instant.parse(timestamp));
	}

	@Test
	void aucuneViolationSansSeuilDefini() {
		givenRule("123", "456", null);
		detector.onPositionUpdated(position("456", 47.2190, -1.5540, "2026-01-10T10:15:00Z"));
		detector.onPositionUpdated(position("123", 47.2184, -1.5536, "2026-01-10T10:15:30Z"));

		assertTrue(publisher.violations().isEmpty());
	}

	@Test
	void distanceNantesParisEnvironDe340km() {
		double d = new Position("1", 47.2184, -1.5536, null)
				.distanceTo(new Position("2", 48.8566, 2.3522, null));
		assertTrue(d >= 335_000.0 && d <= 345_000.0);
	}

	@Test
	void publieUneViolationQuandLesUtilisateursSontTropProches() {
		givenRule("123", "456", 500.0);
		detector.onPositionUpdated(position("456", 47.2190, -1.5540, "2026-01-10T10:15:00Z"));
		detector.onPositionUpdated(position("123", 47.2184, -1.5536, "2026-01-10T10:15:30Z"));

		assertEquals(1, publisher.violations().size());
		Violation violation = publisher.violations().get(0);
		assertEquals("456", violation.otherUserId());
		assertTrue(violation.distance() < 500);
		assertEquals(500.0, violation.threshold());
	}

	@Test
	void aucuneViolationQuandLesUtilisateursSontLoin() {
		givenRule("123", "456", 500.0);
		detector.onPositionUpdated(position("456", 48.8566, 2.3522, "2026-01-10T10:15:00Z"));
		detector.onPositionUpdated(position("123", 47.2184, -1.5536, "2026-01-10T10:15:30Z"));

		assertTrue(publisher.violations().isEmpty());
	}

	@Test
	void ignoreUnePositionPlusAncienneQueLaDerniereConnue() {
		givenRule("123", "456", 500.0);
		detector.onPositionUpdated(position("456", 47.2190, -1.5540, "2026-01-10T10:15:00Z"));
		detector.onPositionUpdated(position("123", 48.8566, 2.3522, "2026-01-10T10:20:00Z"));

		// message en retard : ne doit ni écraser la position ni déclencher de violation
		detector.onPositionUpdated(position("123", 47.2184, -1.5536, "2026-01-10T10:10:00Z"));
		assertTrue(publisher.violations().isEmpty());
	}
}
