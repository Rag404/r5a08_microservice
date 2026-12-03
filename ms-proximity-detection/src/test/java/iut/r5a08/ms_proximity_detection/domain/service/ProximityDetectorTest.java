package iut.r5a08.ms_proximity_detection.domain.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import iut.r5a08.ms_proximity_detection.domain.model.Position;
import iut.r5a08.ms_proximity_detection.domain.model.ProximityRule;
import iut.r5a08.ms_proximity_detection.domain.model.Violation;

/**
 * Tests de ProximityDetector avec des doublures écrites à la main :
 * ni Spring, ni Mockito, ni Kafka, ni Redis.
 */
class ProximityDetectorTest {

	private static final Instant NOW = Instant.parse("2026-01-10T10:15:31Z");

	private FakeProximityRules rules;
	private FakePositionStore positions;
	private FakeViolationPublisher publisher;
	private ProximityDetector detector;

	@BeforeEach
	void setUp() {
		rules = new FakeProximityRules();
		positions = new FakePositionStore();
		publisher = new FakeViolationPublisher();
		detector = new ProximityDetector(rules, positions, publisher, Clock.fixed(NOW, ZoneOffset.UTC));
	}

	private void givenRule(String userId, String otherUserId, Double threshold) {
		rules.addRule(new ProximityRule(userId, otherUserId, threshold));
	}

	private static Position position(String userId, double lat, double lon, String timestamp) {
		return new Position(userId, lat, lon, Instant.parse(timestamp));
	}

	@Test
	void publieUneViolationQuandLesUtilisateursSontTropProches() {
		givenRule("123", "456", 500.0);
		detector.onPositionUpdated(position("456", 47.2190, -1.5540, "2026-01-10T10:15:00Z"));
		detector.onPositionUpdated(position("123", 47.2184, -1.5536, "2026-01-10T10:15:30Z"));

		assertEquals(1, publisher.violations().size());
		Violation violation = publisher.violations().get(0);
		assertEquals("123", violation.userId());
		assertEquals("456", violation.otherUserId());
		assertEquals(73.2, violation.distance());
		assertEquals(500.0, violation.threshold());
		assertEquals(NOW, violation.timestamp());
	}

	@Test
	void aucuneViolationQuandLesUtilisateursSontLoin() {
		givenRule("123", "456", 500.0);
		detector.onPositionUpdated(position("456", 48.8566, 2.3522, "2026-01-10T10:15:00Z"));
		detector.onPositionUpdated(position("123", 47.2184, -1.5536, "2026-01-10T10:15:30Z"));

		assertTrue(publisher.violations().isEmpty());
	}

	@Test
	void aucuneViolationSiLaPositionDeLAutreEstInconnue() {
		givenRule("123", "456", 500.0);
		detector.onPositionUpdated(position("123", 47.2184, -1.5536, "2026-01-10T10:15:30Z"));

		assertTrue(publisher.violations().isEmpty());
	}

	@Test
	void aucuneViolationSansSeuilDefini() {
		givenRule("123", "456", null);
		detector.onPositionUpdated(position("456", 47.2190, -1.5540, "2026-01-10T10:15:00Z"));
		detector.onPositionUpdated(position("123", 47.2184, -1.5536, "2026-01-10T10:15:30Z"));

		assertTrue(publisher.violations().isEmpty());
	}

	@Test
	void aucuneViolationSansRegle() {
		detector.onPositionUpdated(position("456", 47.2190, -1.5540, "2026-01-10T10:15:00Z"));
		detector.onPositionUpdated(position("123", 47.2184, -1.5536, "2026-01-10T10:15:30Z"));

		assertTrue(publisher.violations().isEmpty());
	}

	@Test
	void ignoreUnePositionPlusAncienneQueLaDerniereConnue() {
		givenRule("123", "456", 500.0);
		detector.onPositionUpdated(position("456", 47.2190, -1.5540, "2026-01-10T10:15:00Z"));
		Position recente = position("123", 48.8566, 2.3522, "2026-01-10T10:20:00Z");
		detector.onPositionUpdated(recente);

		// message en retard : ne doit ni écraser la position ni déclencher de violation
		detector.onPositionUpdated(position("123", 47.2184, -1.5536, "2026-01-10T10:10:00Z"));

		assertTrue(publisher.violations().isEmpty());
		assertEquals(recente, positions.lastKnown("123").orElseThrow());
	}

	@Test
	void unePositionPlusRecenteRemplaceLaPrecedenteEtPeutDeclencherUneViolation() {
		givenRule("123", "456", 500.0);
		detector.onPositionUpdated(position("456", 47.2190, -1.5540, "2026-01-10T10:15:00Z"));
		detector.onPositionUpdated(position("123", 48.8566, 2.3522, "2026-01-10T10:20:00Z"));
		Position rapprochee = position("123", 47.2184, -1.5536, "2026-01-10T10:25:00Z");

		detector.onPositionUpdated(rapprochee);

		assertEquals(1, publisher.violations().size());
		assertEquals(rapprochee, positions.lastKnown("123").orElseThrow());
	}

	@Test
	void verifieChaqueRegleDeLUtilisateur() {
		givenRule("123", "456", 500.0);
		givenRule("123", "789", 500.0);
		givenRule("123", "999", 50.0);
		detector.onPositionUpdated(position("456", 47.2190, -1.5540, "2026-01-10T10:15:00Z"));
		detector.onPositionUpdated(position("789", 48.8566, 2.3522, "2026-01-10T10:15:00Z"));
		detector.onPositionUpdated(position("999", 47.2190, -1.5540, "2026-01-10T10:15:00Z"));
		detector.onPositionUpdated(position("123", 47.2184, -1.5536, "2026-01-10T10:15:30Z"));

		assertEquals(1, publisher.violations().size());
		assertEquals("456", publisher.violations().get(0).otherUserId());
	}

	@Test
	void leConstructeurParDefautDateLaViolationAvecLHorlogeSysteme() {
		ProximityDetector defaultDetector = new ProximityDetector(rules, positions, publisher);
		givenRule("123", "456", 500.0);
		Instant avant = Instant.now();
		defaultDetector.onPositionUpdated(position("456", 47.2190, -1.5540, "2026-01-10T10:15:00Z"));
		defaultDetector.onPositionUpdated(position("123", 47.2184, -1.5536, "2026-01-10T10:15:30Z"));

		Instant date = publisher.violations().get(0).timestamp();
		assertTrue(!date.isBefore(avant) && !date.isAfter(Instant.now()));
	}
}
