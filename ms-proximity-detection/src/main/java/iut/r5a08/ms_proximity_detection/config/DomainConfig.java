package iut.r5a08.ms_proximity_detection.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import iut.r5a08.ms_proximity_detection.domain.port.in.DetectProximityUseCase;
import iut.r5a08.ms_proximity_detection.domain.port.out.PositionStore;
import iut.r5a08.ms_proximity_detection.domain.port.out.ProximityRules;
import iut.r5a08.ms_proximity_detection.domain.port.out.ViolationPublisher;
import iut.r5a08.ms_proximity_detection.domain.service.ProximityDetector;

/**
 * Assemblage Spring : le domaine ne porte aucune annotation, on construit
 * ici ProximityDetector avec les adaptateurs que Spring injecte.
 */
@Configuration
public class DomainConfig {

	@Bean
	DetectProximityUseCase detectProximity(ProximityRules rules,
			PositionStore positions,
			ViolationPublisher publisher) {
		return new ProximityDetector(rules, positions, publisher);
	}
}
