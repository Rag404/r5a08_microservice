package iut.r5a08.ms_proximity_detection;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import iut.r5a08.ms_proximity_detection.domain.port.api.DetectProximityUseCase;
import iut.r5a08.ms_proximity_detection.domain.service.ProximityDetector;

/**
 * Démarre le contexte Spring complet (sans Kafka ni Redis : le listener n'est pas
 * lancé et les connexions sont paresseuses). Sert de point de comparaison de durée
 * avec les tests du domaine (exercice 7.3).
 */
@SpringBootTest(properties = "spring.kafka.listener.auto-startup=false")
class MsProximityDetectionApplicationTests {

	@Autowired
	private DetectProximityUseCase detectProximity;

	@Test
	void leContexteAssembleLeDomaine() {
		assertInstanceOf(ProximityDetector.class, detectProximity);
	}
}
