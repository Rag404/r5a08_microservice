package iut.r5a08.ms_proximity_detection.adapters.spi.memory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import iut.r5a08.ms_proximity_detection.domain.model.Position;

class InMemoryPositionStoreTest {

	private final InMemoryPositionStore store = new InMemoryPositionStore();

	@Test
	void positionInconnue() {
		assertTrue(store.lastKnown("123").isEmpty());
	}

	@Test
	void retourneLaDernierePositionEnregistree() {
		Position first = new Position("123", 1, 1, Instant.parse("2026-01-10T10:00:00Z"));
		Position second = new Position("123", 2, 2, Instant.parse("2026-01-10T10:05:00Z"));

		store.save(first);
		store.save(second);

		assertEquals(second, store.lastKnown("123").orElseThrow());
	}
}
