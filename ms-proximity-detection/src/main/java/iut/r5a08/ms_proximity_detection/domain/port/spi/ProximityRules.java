package iut.r5a08.ms_proximity_detection.domain.port.spi;

import java.util.List;

import iut.r5a08.ms_proximity_detection.domain.model.ProximityRule;

/** Port secondaire : règles d'éloignement dont le domaine a besoin. */
public interface ProximityRules {

	/** Utilisateurs dont userId doit rester éloigné, avec leur seuil. */
	List<ProximityRule> rulesFor(String userId);
}
