package iut.r5a08.ms_proximity_detection.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import iut.r5a08.ms_proximity_detection.event.LocationUpdatedEvent;
import iut.r5a08.ms_proximity_detection.event.ProximityViolationEvent;
import iut.r5a08.ms_proximity_detection.event.ProximityViolationEvent.Position;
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

		Map<String, Double> rules = ruleRepository.findRulesFor(location.userId());
		List<ProximityViolationEvent> violations = new ArrayList<>();

		rules.forEach((otherUserId, minDistance) -> locationStore.get(otherUserId).ifPresent(other -> {
			double distance = GeoUtils.distanceMeters(
					location.latitude(), location.longitude(),
					other.latitude(), other.longitude());

			if (distance < minDistance) {
				ProximityViolationEvent violation = new ProximityViolationEvent(
						location.userId(), otherUserId,
						distance, minDistance,
						Position.of(location), Position.of(other),
						Instant.now());
				log.info("Violation : {} est à {} m de {} (minimum {} m)",
						location.userId(), Math.round(distance), otherUserId, minDistance);
				violationPublisher.publish(violation);
				violations.add(violation);
			}
		}));

		return violations;
	}
}