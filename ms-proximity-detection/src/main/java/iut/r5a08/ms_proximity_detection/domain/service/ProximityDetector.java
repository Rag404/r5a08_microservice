package iut.r5a08.ms_proximity_detection.domain.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import iut.r5a08.ms_proximity_detection.domain.model.Position;
import iut.r5a08.ms_proximity_detection.domain.model.ProximityRule;
import iut.r5a08.ms_proximity_detection.domain.model.Violation;

/**
 * Algorithme de détection des violations, en Java pur.
 * <p>
 * Pour l'instant il reçoit les règles et l'accès aux positions en paramètres ;
 * il passera par les ports à l'exercice 4.
 */
public class ProximityDetector {

	public List<Violation> detect(Position position, List<ProximityRule> rules,
			Function<String, Optional<Position>> lastKnown, Instant detectedAt) {
		List<Violation> violations = new ArrayList<>();
		for (ProximityRule rule : rules) {
			if (!rule.hasThreshold()) {
				continue;
			}
			Optional<Position> other = lastKnown.apply(rule.otherUserId());
			if (other.isEmpty()) {
				continue;
			}
			double distance = position.distanceTo(other.get());
			if (rule.isViolatedAt(distance)) {
				violations.add(Violation.of(rule, distance, detectedAt));
			}
		}
		return violations;
	}
}
