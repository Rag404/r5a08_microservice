package iut.r5a08.ms_proximity_detection.domain.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import iut.r5a08.ms_proximity_detection.domain.model.ProximityRule;
import iut.r5a08.ms_proximity_detection.domain.port.spi.ProximityRules;

final class FakeProximityRules implements ProximityRules {

	private final Map<String, List<ProximityRule>> rulesByUser = new HashMap<>();

	void addRule(ProximityRule rule) {
		rulesByUser.computeIfAbsent(rule.userId(), ignored -> new ArrayList<>()).add(rule);
	}

	@Override
	public List<ProximityRule> rulesFor(String userId) {
		return List.copyOf(rulesByUser.getOrDefault(userId, List.of()));
	}
}
