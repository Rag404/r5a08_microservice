package iut.r5a08.ms_proximity_detection.adapters.out.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import iut.r5a08.ms_proximity_detection.domain.model.Violation;
import iut.r5a08.ms_proximity_detection.domain.port.out.ViolationPublisher;
import tools.jackson.databind.ObjectMapper;

/**
 * Adaptateur secondaire : publie les violations sur le topic
 * {@code proximity.violation.detected}, avec userId comme clé.
 */
@Component
public class KafkaViolationPublisher implements ViolationPublisher {

	private static final Logger log = LoggerFactory.getLogger(KafkaViolationPublisher.class);

	private final KafkaTemplate<String, String> kafkaTemplate;
	private final ObjectMapper objectMapper;
	private final String topic;

	public KafkaViolationPublisher(KafkaTemplate<String, String> kafkaTemplate,
			ObjectMapper objectMapper,
			@Value("${app.kafka.topics.violation-detected}") String topic) {
		this.kafkaTemplate = kafkaTemplate;
		this.objectMapper = objectMapper;
		this.topic = topic;
	}

	@Override
	public void publish(Violation violation) {
		String payload = objectMapper.writeValueAsString(ProximityViolationMessage.from(violation));
		log.info("Violation : {} est à {} m de {} (seuil {} m)",
				violation.userId(), violation.distance(), violation.otherUserId(), violation.threshold());
		kafkaTemplate.send(topic, violation.userId(), payload)
				.whenComplete((result, ex) -> {
					if (ex != null) {
						log.error("Échec de publication de la violation {}", payload, ex);
					}
				});
	}
}
