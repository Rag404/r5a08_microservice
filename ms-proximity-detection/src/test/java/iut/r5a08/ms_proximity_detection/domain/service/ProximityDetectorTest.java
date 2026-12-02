package iut.r5a08.ms_proximity_detection.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import iut.r5a08.ms_proximity_detection.adapters.spi.memory.InMemoryPositionStore;
import iut.r5a08.ms_proximity_detection.domain.model.Position;
import iut.r5a08.ms_proximity_detection.domain.model.ProximityRule;
import iut.r5a08.ms_proximity_detection.domain.model.Violation;
import iut.r5a08.ms_proximity_detection.domain.port.spi.ProximityRules;
import iut.r5a08.ms_proximity_detection.domain.port.spi.ViolationPublisher;

/**
 * Reprise des tests de l'ancien ProximityDetectionService sur ProximityDetector
 * (à réécrire avec des fakes à l'exercice 7).
 */
class ProximityDetectorTest {

	private ProximityRules rules;
	private ViolationPublisher publisher;
	private ProximityDetector detector;

	@BeforeEach
	void setUp() {
		rules = mock(ProximityRules.class);
		publisher = mock(ViolationPublisher.class);
		detector = new ProximityDetector(rules, new InMemoryPositionStore(), publisher);
	}

	private void givenRule(String userId, String otherUserId, Double threshold) {
		when(rules.rulesFor(userId)).thenReturn(List.of(new ProximityRule(userId, otherUserId, threshold)));
	}

	private static Position position(String userId, double lat, double lon, String timestamp) {
		return new Position(userId, lat, lon, Instant.parse(timestamp));
	}

	@Test
	void aucuneViolationSansSeuilDefini() {
		givenRule("123", "456", null);
		detector.onPositionUpdated(position("456", 47.2190, -1.5540, "2026-01-10T10:15:00Z"));
		detector.onPositionUpdated(position("123", 47.2184, -1.5536, "2026-01-10T10:15:30Z"));

		verify(publisher, never()).publish(any());
	}

	@Test
	void distanceNantesParisEnvironDe340km() {
		double d = new Position("1", 47.2184, -1.5536, null)
				.distanceTo(new Position("2", 48.8566, 2.3522, null));
		assertThat(d).isBetween(335_000.0, 345_000.0);
	}

	@Test
	void publieUneViolationQuandLesUtilisateursSontTropProches() {
		givenRule("123", "456", 500.0);
		detector.onPositionUpdated(position("456", 47.2190, -1.5540, "2026-01-10T10:15:00Z"));
		detector.onPositionUpdated(position("123", 47.2184, -1.5536, "2026-01-10T10:15:30Z"));

		ArgumentCaptor<Violation> captor = ArgumentCaptor.forClass(Violation.class);
		verify(publisher).publish(captor.capture());
		assertThat(captor.getValue().otherUserId()).isEqualTo("456");
		assertThat(captor.getValue().distance()).isLessThan(500);
		assertThat(captor.getValue().threshold()).isEqualTo(500.0);
	}

	@Test
	void aucuneViolationQuandLesUtilisateursSontLoin() {
		givenRule("123", "456", 500.0);
		detector.onPositionUpdated(position("456", 48.8566, 2.3522, "2026-01-10T10:15:00Z"));
		detector.onPositionUpdated(position("123", 47.2184, -1.5536, "2026-01-10T10:15:30Z"));

		verify(publisher, never()).publish(any());
	}

	@Test
	void ignoreUnePositionPlusAncienneQueLaDerniereConnue() {
		givenRule("123", "456", 500.0);
		detector.onPositionUpdated(position("456", 47.2190, -1.5540, "2026-01-10T10:15:00Z"));
		detector.onPositionUpdated(position("123", 48.8566, 2.3522, "2026-01-10T10:20:00Z"));

		// message en retard : ne doit ni écraser la position ni déclencher de violation
		detector.onPositionUpdated(position("123", 47.2184, -1.5536, "2026-01-10T10:10:00Z"));
		verify(publisher, never()).publish(any());
	}
}
