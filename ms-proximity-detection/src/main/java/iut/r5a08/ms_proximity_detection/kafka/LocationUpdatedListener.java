package iut.r5a08.ms_proximity_detection.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import iut.r5a08.ms_proximity_detection.event.LocationUpdatedEvent;
import iut.r5a08.ms_proximity_detection.service.ProximityDetectionService;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

/**
 * Consomme les événements {@code user.location.updated} publiés par MS-Location.
 */
@Component
public class LocationUpdatedListener {

	private static final Logger log = LoggerFactory.getLogger(LocationUpdatedListener.class);

	private final ObjectMapper objectMapper;
	private final ProximityDetectionService detectionService;

	public LocationUpdatedListener(ObjectMapper objectMapper, ProximityDetectionService detectionService) {
		this.objectMapper = objectMapper;
		this.detectionService = detectionService;
	}

	@KafkaListener(topics = "${app.kafka.topics.location-updated}")
	public void onLocationUpdated(String payload) {
		LocationUpdatedEvent event;
		try {
			event = objectMapper.readValue(payload, LocationUpdatedEvent.class);
		} catch (JacksonException e) {
			log.warn("Message ignoré (JSON invalide) : {}", payload, e);
			return;
		}
		if (event.userId() == null) {
			log.warn("Message ignoré (userId manquant) : {}", payload);
			return;
		}
		log.debug("Position reçue : {}", event);
		detectionService.handle(event);
	}
}