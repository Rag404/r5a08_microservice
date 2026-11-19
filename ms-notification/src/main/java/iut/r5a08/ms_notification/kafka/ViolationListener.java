package iut.r5a08.ms_notification.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import iut.r5a08.ms_notification.event.ProximityViolationEvent;
import iut.r5a08.ms_notification.service.EmailNotificationService;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

/**
 * Consomme les événements {@code proximity.violation.detected} et déclenche l'envoi d'un email.
 */
@Component
public class ViolationListener {

	private static final Logger log = LoggerFactory.getLogger(ViolationListener.class);

	private final ObjectMapper objectMapper;
	private final EmailNotificationService notificationService;

	public ViolationListener(ObjectMapper objectMapper, EmailNotificationService notificationService) {
		this.objectMapper = objectMapper;
		this.notificationService = notificationService;
	}

	@KafkaListener(topics = "${app.kafka.topics.violation-detected}")
	public void onViolation(String payload) {
		ProximityViolationEvent event;
		try {
			event = objectMapper.readValue(payload, ProximityViolationEvent.class);
		} catch (JacksonException e) {
			log.warn("Message ignoré (JSON invalide) : {}", payload, e);
			return;
		}
		if (event.userId() == null || event.otherUserId() == null) {
			log.warn("Message ignoré (identifiants manquants) : {}", payload);
			return;
		}
		notificationService.notifyAdmin(event);
	}
}
