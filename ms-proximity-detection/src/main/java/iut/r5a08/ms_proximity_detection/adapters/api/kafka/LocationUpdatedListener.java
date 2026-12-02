package iut.r5a08.ms_proximity_detection.adapters.api.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import iut.r5a08.ms_proximity_detection.domain.port.api.DetectProximityUseCase;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

/**
 * Adaptateur primaire : consomme les événements {@code user.location.updated}
 * publiés par MS-Location, les convertit en Position et appelle le domaine.
 */
@Component
public class LocationUpdatedListener {

	private static final Logger log = LoggerFactory.getLogger(LocationUpdatedListener.class);

	private final ObjectMapper objectMapper;
	private final DetectProximityUseCase detectProximity;

	public LocationUpdatedListener(ObjectMapper objectMapper, DetectProximityUseCase detectProximity) {
		this.objectMapper = objectMapper;
		this.detectProximity = detectProximity;
	}

	@KafkaListener(topics = "${app.kafka.topics.location-updated}")
	public void onLocationUpdated(String payload) {
		LocationUpdatedMessage message;
		try {
			message = objectMapper.readValue(payload, LocationUpdatedMessage.class);
		} catch (JacksonException e) {
			log.warn("Message ignoré (JSON invalide) : {}", payload, e);
			return;
		}
		if (message.userId() == null) {
			log.warn("Message ignoré (userId manquant) : {}", payload);
			return;
		}
		log.debug("Position reçue : {}", message);
		detectProximity.onPositionUpdated(message.toPosition());
	}
}
