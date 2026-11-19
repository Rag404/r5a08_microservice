package iut.r5a08.ms_location.kafka;

import iut.r5a08.ms_location.model.Location;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

/**
 * Publie un événement Kafka à chaque mise à jour de localisation.
 */
@Component
public class LocationEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(LocationEventPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String topic;

    public LocationEventPublisher(KafkaTemplate<String, String> kafkaTemplate,
                                  ObjectMapper objectMapper,
                                  @Value("${app.kafka.topics.location-updated}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.topic = topic;
    }

    public void publish(Location location) {
        String userId = String.valueOf(location.getUserId());
        LocationUpdatedEvent event = new LocationUpdatedEvent(
                userId,
                location.getLatitude(),
                location.getLongitude(),
                location.getTimestamp());

        String payload = objectMapper.writeValueAsString(event);
        // clé = userId : tous les messages d'un même utilisateur restent ordonnés dans la même partition
        kafkaTemplate.send(topic, userId, payload)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Échec de publication sur {} : {}", topic, payload, ex);
                    } else {
                        log.debug("Événement publié sur {} : {}", topic, payload);
                    }
                });
    }
}
