package iut.r5a08.ms_proximity_detection.domain.service;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

import iut.r5a08.ms_proximity_detection.domain.model.Position;
import iut.r5a08.ms_proximity_detection.domain.model.ProximityRule;
import iut.r5a08.ms_proximity_detection.domain.model.Violation;
import iut.r5a08.ms_proximity_detection.domain.port.api.DetectProximityUseCase;
import iut.r5a08.ms_proximity_detection.domain.port.spi.PositionStore;
import iut.r5a08.ms_proximity_detection.domain.port.spi.ProximityRules;
import iut.r5a08.ms_proximity_detection.domain.port.spi.ViolationPublisher;

/**
 * Algorithme de détection des violations. Ne dépend que du modèle et des ports.
 */
public class ProximityDetector implements DetectProximityUseCase {

	private final ProximityRules rules;
	private final PositionStore positions;
	private final ViolationPublisher publisher;
	private final Clock clock;

	public ProximityDetector(ProximityRules rules, PositionStore positions, ViolationPublisher publisher) {
		this(rules, positions, publisher, Clock.systemUTC());
	}

	/** @param clock horloge utilisée pour dater les violations (fixable dans les tests) */
	public ProximityDetector(ProximityRules rules, PositionStore positions, ViolationPublisher publisher,
			Clock clock) {
		this.rules = rules;
		this.positions = positions;
		this.publisher = publisher;
		this.clock = clock;
	}

	/**
	 * Mémorise la position, sauf si elle est plus ancienne que la dernière connue,
	 * puis vérifie chaque règle d'éloignement portée par l'utilisateur.
	 */
	@Override
	public void onPositionUpdated(Position position) {
		Optional<Position> current = positions.lastKnown(position.userId());
		if (current.isPresent() && position.isOlderThan(current.get())) {
			return;
		}
		positions.save(position);

		for (ProximityRule rule : rules.rulesFor(position.userId())) {
			if (!rule.hasThreshold()) {
				continue;
			}
			Optional<Position> other = positions.lastKnown(rule.otherUserId());
			if (other.isEmpty()) {
				continue;
			}
			double distance = position.distanceTo(other.get());
			if (rule.isViolatedAt(distance)) {
				publisher.publish(Violation.of(rule, distance, Instant.now(clock)));
			}
		}
	}
}
