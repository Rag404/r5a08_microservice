package iut.r5a08.ms_proximity_detection.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import iut.r5a08.ms_proximity_detection.event.LocationUpdatedEvent;
import iut.r5a08.ms_proximity_detection.event.ProximityViolationEvent;
import iut.r5a08.ms_proximity_detection.kafka.ViolationPublisher;

@Service
public class ProximityDetectionService {

	private static final Logger log = LoggerFactory.getLogger(ProximityDetectionService.class);

	private final LocationStore locationStore;
	private final ProximityRuleRepository ruleRepository;
	private final ViolationPublisher violationPublisher;

	public ProximityDetectionService(LocationStore locationStore,
			ProximityRuleRepository ruleRepository,
			ViolationPublisher violationPublisher) {
		this.locationStore = locationStore;
		this.ruleRepository = ruleRepository;
		this.violationPublisher = violationPublisher;
	}

	/**
	 * Traite une nouvelle position : la mémorise, puis vérifie chaque règle
	 * d'éloignement concernant cet utilisateur.
	 *
	 * @return les violations détectées (et publiées)
	 */
	public List<ProximityViolationEvent> handle(LocationUpdatedEvent location) {
		if (!locationStore.update(location)) {
			log.debug("Position obsolète ignorée pour l'utilisateur {}", location.userId());
			return List.of();
		}

		List<ProximityViolationEvent> violations = new ArrayList<>();

		for (String otherUserId : ruleRepository.getRestrictedUsers(location.userId())) {
			Double threshold = ruleRepository.getThreshold(location.userId(), otherUserId);
			if (threshold == null) {
				log.warn("Aucun seuil défini entre {} et {} : règle ignorée", location.userId(), otherUserId);
				continue;
			}
			Optional<LocationUpdatedEvent> other = locationStore.get(otherUserId);
			if (other.isEmpty()) {
				continue;
			}

			double distance = GeoUtils.distanceMeters(
					location.latitude(), location.longitude(),
					other.get().latitude(), other.get().longitude());

			if (distance < threshold) {
				ProximityViolationEvent violation = new ProximityViolationEvent(
						location.userId(), otherUserId,
						Math.round(distance * 10) / 10.0, threshold,
						Instant.now());
				log.info("Violation : {} est à {} m de {} (seuil {} m)",
						location.userId(), violation.distance(), otherUserId, threshold);
				violationPublisher.publish(violation);
				violations.add(violation);
			}
		}

		return violations;
	}
}