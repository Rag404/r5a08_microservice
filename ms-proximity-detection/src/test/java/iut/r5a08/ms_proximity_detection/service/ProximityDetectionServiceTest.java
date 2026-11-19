package iut.r5a08.ms_proximity_detection.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import iut.r5a08.ms_proximity_detection.event.LocationUpdatedEvent;
import iut.r5a08.ms_proximity_detection.event.ProximityViolationEvent;
import iut.r5a08.ms_proximity_detection.kafka.ViolationPublisher;

class ProximityDetectionServiceTest {

	private ProximityRuleRepository rules;
	private ViolationPublisher publisher;
	private ProximityDetectionService service;

	@BeforeEach
	void setUp() {
		rules = mock(ProximityRuleRepository.class);
		publisher = mock(ViolationPublisher.class);
		service = new ProximityDetectionService(new LocationStore(), rules, publisher);
	}

	private void givenRule(String userId, String otherUserId, double threshold) {
		when(rules.getRestrictedUsers(userId)).thenReturn(Set.of(otherUserId));
		when(rules.getThreshold(userId, otherUserId)).thenReturn(threshold);
	}

	@Test
	void aucuneViolationSansSeuilDefini() {
		when(rules.getRestrictedUsers("123")).thenReturn(Set.of("456"));
		when(rules.getThreshold("123", "456")).thenReturn(null);
		service.handle(new LocationUpdatedEvent("456", 47.2190, -1.5540, Instant.parse("2026-01-10T10:15:00Z")));

		assertThat(service.handle(new LocationUpdatedEvent("123", 47.2184, -1.5536, Instant.parse("2026-01-10T10:15:30Z"))))
				.isEmpty();
		verify(publisher, never()).publish(any());
	}

	@Test
	void distanceNantesParisEnvironDe340km() {
		double d = GeoUtils.distanceMeters(47.2184, -1.5536, 48.8566, 2.3522);
		assertThat(d).isBetween(335_000.0, 345_000.0);
	}

	@Test
	void publieUneViolationQuandLesUtilisateursSontTropProches() {
		givenRule("123", "456", 500.0);
		service.handle(new LocationUpdatedEvent("456", 47.2190, -1.5540, Instant.parse("2026-01-10T10:15:00Z")));

		List<ProximityViolationEvent> violations =
				service.handle(new LocationUpdatedEvent("123", 47.2184, -1.5536, Instant.parse("2026-01-10T10:15:30Z")));

		assertThat(violations).hasSize(1);
		assertThat(violations.getFirst().otherUserId()).isEqualTo("456");
		assertThat(violations.getFirst().distance()).isLessThan(500);
		assertThat(violations.getFirst().threshold()).isEqualTo(500.0);
		verify(publisher).publish(any());
	}

	@Test
	void aucuneViolationQuandLesUtilisateursSontLoin() {
		givenRule("123", "456", 500.0);
		service.handle(new LocationUpdatedEvent("456", 48.8566, 2.3522, Instant.parse("2026-01-10T10:15:00Z")));

		assertThat(service.handle(new LocationUpdatedEvent("123", 47.2184, -1.5536, Instant.parse("2026-01-10T10:15:30Z"))))
				.isEmpty();
		verify(publisher, never()).publish(any());
	}

	@Test
	void ignoreUnePositionPlusAncienneQueLaDerniereConnue() {
		givenRule("123", "456", 500.0);
		service.handle(new LocationUpdatedEvent("456", 47.2190, -1.5540, Instant.parse("2026-01-10T10:15:00Z")));
		service.handle(new LocationUpdatedEvent("123", 48.8566, 2.3522, Instant.parse("2026-01-10T10:20:00Z")));

		// message en retard : ne doit ni écraser la position ni déclencher de violation
		assertThat(service.handle(new LocationUpdatedEvent("123", 47.2184, -1.5536, Instant.parse("2026-01-10T10:10:00Z"))))
				.isEmpty();
	}
}