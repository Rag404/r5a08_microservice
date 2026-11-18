package iut.r5a08.ms_proximity_detection.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import iut.r5a08.ms_proximity_detection.event.ProximityViolationEvent;
import tools.jackson.databind.ObjectMapper;

/**
 * Publie les violations sur le topic {@code proximity.violation.detected}.
 */
@Component
public class ViolationPublisher {

	private static final Logger log = LoggerFactory.getLogger(ViolationPublisher.class);

	private final KafkaTemplate<String, String> kafkaTemplate;
	private final ObjectMapper objectMapper;
	private final String topic;

	public ViolationPublisher(KafkaTemplate<String, String> kafkaTemplate,
			ObjectMapper objectMapper,
			@Value("${app.kafka.topics.violation-detected}") String topic) {
		this.kafkaTemplate = kafkaTemplate;
		this.objectMapper = objectMapper;
		this.topic = topic;
	}

	public void publish(ProximityViolationEvent violation) {
		String payload = objectMapper.writeValueAsString(violation);
		kafkaTemplate.send(topic, violation.userId(), payload)
				.whenComplete((result, ex) -> {
					if (ex != null) {
						log.error("Échec de publication de la violation {}", payload, ex);
					}
				});
	}
}