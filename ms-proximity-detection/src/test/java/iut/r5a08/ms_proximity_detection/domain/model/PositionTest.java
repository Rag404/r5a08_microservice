package iut.r5a08.ms_proximity_detection.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;

import org.junit.jupiter.api.Test;

class PositionTest {

	private static Position at(String timestamp) {
		return new Position("123", 47.2184, -1.5536, timestamp == null ? null : Instant.parse(timestamp));
	}

	@Test
	void distanceNantesParisEnvironDe340km() {
		Position nantes = new Position("1", 47.2184, -1.5536, null);
		Position paris = new Position("2", 48.8566, 2.3522, null);

		double d = nantes.distanceTo(paris);

		assertTrue(d >= 335_000.0 && d <= 345_000.0);
		assertEquals(d, paris.distanceTo(nantes), 1e-6);
	}

	@Test
	void distanceNulleEntreDeuxPointsIdentiques() {
		Position p = at(null);
		assertEquals(0.0, p.distanceTo(p));
	}

	@Test
	void unePositionAnterieureEstPlusAncienne() {
		assertTrue(at("2026-01-10T10:10:00Z").isOlderThan(at("2026-01-10T10:20:00Z")));
	}

	@Test
	void unePositionPosterieureOuDeMemeInstantNEstPasPlusAncienne() {
		assertFalse(at("2026-01-10T10:30:00Z").isOlderThan(at("2026-01-10T10:20:00Z")));
		assertFalse(at("2026-01-10T10:20:00Z").isOlderThan(at("2026-01-10T10:20:00Z")));
	}

	@Test
	void sansHorodatageOnNePeutPasDireQuUnePositionEstPlusAncienne() {
		assertFalse(at(null).isOlderThan(at("2026-01-10T10:20:00Z")));
		assertFalse(at("2026-01-10T10:10:00Z").isOlderThan(at(null)));
	}

	@Test
	void lUtilisateurEstObligatoire() {
		assertThrows(NullPointerException.class, () -> new Position(null, 0, 0, null));
	}
}
