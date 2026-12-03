package iut.r5a08.ms_proximity_detection.domain.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ProximityRuleTest {

	private final ProximityRule rule = new ProximityRule("123", "456", 100.0);

	@Test
	void violeeSiLaDistanceEstStrictementInferieureAuSeuil() {
		assertTrue(rule.isViolatedAt(99.9));
	}

	@Test
	void respecteeSiLaDistanceEstEgaleOuSuperieureAuSeuil() {
		assertFalse(rule.isViolatedAt(100));
		assertFalse(rule.isViolatedAt(250));
	}

	@Test
	void uneRegleSansSeuilNEstJamaisViolee() {
		ProximityRule sansSeuil = new ProximityRule("123", "456", null);

		assertFalse(sansSeuil.hasThreshold());
		assertFalse(sansSeuil.isViolatedAt(0));
		assertTrue(rule.hasThreshold());
	}

	@Test
	void lesDeuxUtilisateursSontObligatoires() {
		assertThrows(NullPointerException.class, () -> new ProximityRule(null, "456", 100.0));
		assertThrows(NullPointerException.class, () -> new ProximityRule("123", null, 100.0));
	}
}
