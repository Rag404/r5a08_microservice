package iut.r5a08.ms_proximity_detection.adapters.spi.kafka;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.concurrent.CompletableFuture;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import iut.r5a08.ms_proximity_detection.domain.model.Violation;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/**
 * Test de l'adaptateur Kafka sortant sans broker : KafkaTemplate est simulé.
 */
class KafkaViolationPublisherTest {

	private static final String TOPIC = "proximity.violation.detected";

	private final ObjectMapper mapper = JsonMapper.builder().build();
	private KafkaTemplate<String, String> kafka;
	private KafkaViolationPublisher publisher;

	@BeforeEach
	@SuppressWarnings("unchecked")
	void setUp() {
		kafka = mock(KafkaTemplate.class);
		publisher = new KafkaViolationPublisher(kafka, mapper, TOPIC);
	}

	private final Violation violation =
			new Violation("123", "456", 85.0, 100.0, Instant.parse("2026-01-10T10:15:31Z"));

	@Test
	void publieLeJsonDuContratAvecUserIdCommeCle() {
		when(kafka.send(eq(TOPIC), eq("123"), anyString()))
				.thenReturn(CompletableFuture.completedFuture(mock(SendResult.class)));

		publisher.publish(violation);

		ArgumentCaptor<String> payload = ArgumentCaptor.forClass(String.class);
		verify(kafka).send(eq(TOPIC), eq("123"), payload.capture());
		JsonNode json = mapper.readTree(payload.getValue());
		assertEquals("123", json.get("userId").asString());
		assertEquals("456", json.get("otherUserId").asString());
		assertEquals(85.0, json.get("distance").asDouble());
		assertEquals(100.0, json.get("threshold").asDouble());
		assertEquals("2026-01-10T10:15:31Z", json.get("timestamp").asString());
		assertEquals(5, json.size());
	}

	@Test
	void unEchecDEnvoiEstJusteJournalise() {
		when(kafka.send(eq(TOPIC), eq("123"), anyString()))
				.thenReturn(CompletableFuture.failedFuture(new IllegalStateException("broker indisponible")));

		publisher.publish(violation);

		verify(kafka).send(eq(TOPIC), eq("123"), anyString());
	}
}
