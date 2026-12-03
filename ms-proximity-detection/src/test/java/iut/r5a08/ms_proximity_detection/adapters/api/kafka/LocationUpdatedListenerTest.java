package iut.r5a08.ms_proximity_detection.adapters.api.kafka;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import iut.r5a08.ms_proximity_detection.domain.model.Position;
import tools.jackson.databind.json.JsonMapper;

class LocationUpdatedListenerTest {

	private final List<Position> received = new ArrayList<>();
	private final LocationUpdatedListener listener =
			new LocationUpdatedListener(JsonMapper.builder().build(), received::add);

	@Test
	void convertitLeMessageEnPositionEtAppelleLeDomaine() {
		listener.onLocationUpdated("""
				{"userId":"123","latitude":47.2184,"longitude":-1.5536,"timestamp":"2026-01-10T10:15:30Z"}""");

		assertEquals(List.of(new Position("123", 47.2184, -1.5536, Instant.parse("2026-01-10T10:15:30Z"))),
				received);
	}

	@Test
	void ignoreUnMessageJsonInvalide() {
		listener.onLocationUpdated("pas du json");

		assertTrue(received.isEmpty());
	}

	@Test
	void ignoreUnMessageSansUserId() {
		listener.onLocationUpdated("""
				{"latitude":47.2184,"longitude":-1.5536}""");

		assertTrue(received.isEmpty());
	}
}
