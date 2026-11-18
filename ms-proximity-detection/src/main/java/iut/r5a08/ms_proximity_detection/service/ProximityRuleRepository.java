package iut.r5a08.ms_proximity_detection.service;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

/**
 * Lecture des règles d'éloignement dans Redis.
 * <p>
 * Format attendu : un hash par utilisateur
 * <pre>
 * HSET rules:user:123 456 500     # 123 doit rester à au moins 500 m de 456
 * HSET rules:user:456 123 500     # (la règle est enregistrée dans les deux sens)
 * </pre>
 */
@Repository
public class ProximityRuleRepository {

	private static final Logger log = LoggerFactory.getLogger(ProximityRuleRepository.class);

	private final StringRedisTemplate redis;
	private final String keyPrefix;

	public ProximityRuleRepository(StringRedisTemplate redis,
			@Value("${app.redis.rules-key-prefix}") String keyPrefix) {
		this.redis = redis;
		this.keyPrefix = keyPrefix;
	}

	/**
	 * @return pour l'utilisateur donné : identifiant de l'autre utilisateur -> distance minimale en mètres
	 */
	public Map<String, Double> findRulesFor(String userId) {
		Map<Object, Object> raw = redis.opsForHash().entries(keyPrefix + userId);
		Map<String, Double> rules = new HashMap<>();
		raw.forEach((otherUserId, distance) -> {
			try {
				rules.put(otherUserId.toString(), Double.parseDouble(distance.toString()));
			} catch (NumberFormatException e) {
				log.warn("Règle invalide ignorée pour {} -> {} : '{}'", userId, otherUserId, distance);
			}
		});
		return rules;
	}
}