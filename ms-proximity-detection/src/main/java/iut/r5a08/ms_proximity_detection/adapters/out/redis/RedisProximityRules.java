package iut.r5a08.ms_proximity_detection.adapters.out.redis;

import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import iut.r5a08.ms_proximity_detection.domain.model.ProximityRule;
import iut.r5a08.ms_proximity_detection.domain.port.out.ProximityRules;

/**
 * Adaptateur secondaire : lit les règles d'éloignement dans Redis.
 * <p>
 * Format (cf. sujet du TP3) :
 * <pre>
 * restricted:users:{userId}                     Set    : utilisateurs dont {userId} doit rester éloigné
 * restricted:threshold:{userId}:{otherUserId}   String : distance minimale en mètres
 *
 * SADD restricted:users:42 7
 * SET  restricted:threshold:42:7 100
 * </pre>
 * Une règle n'est vue que depuis l'utilisateur qui la porte : pour qu'un déplacement
 * de 7 soit aussi contrôlé, il faut également {@code SADD restricted:users:7 42}.
 * Le seuil peut n'être défini que dans un sens : on cherche {@code userId:otherUserId}
 * puis {@code otherUserId:userId}. Un seuil absent ou invalide donne une règle sans seuil.
 */
@Component
public class RedisProximityRules implements ProximityRules {

	private static final Logger log = LoggerFactory.getLogger(RedisProximityRules.class);

	static final String USERS_KEY_PREFIX = "restricted:users:";
	static final String THRESHOLD_KEY_PREFIX = "restricted:threshold:";

	private final StringRedisTemplate redis;

	public RedisProximityRules(StringRedisTemplate redis) {
		this.redis = redis;
	}

	@Override
	public List<ProximityRule> rulesFor(String userId) {
		Set<String> others = redis.opsForSet().members(USERS_KEY_PREFIX + userId);
		if (others == null) {
			return List.of();
		}
		return others.stream()
				.map(otherUserId -> new ProximityRule(userId, otherUserId, threshold(userId, otherUserId)))
				.toList();
	}

	private Double threshold(String userId, String otherUserId) {
		String value = redis.opsForValue().get(THRESHOLD_KEY_PREFIX + userId + ":" + otherUserId);
		if (value == null) {
			value = redis.opsForValue().get(THRESHOLD_KEY_PREFIX + otherUserId + ":" + userId);
		}
		if (value == null) {
			log.warn("Aucun seuil défini entre {} et {}", userId, otherUserId);
			return null;
		}
		try {
			return Double.parseDouble(value);
		} catch (NumberFormatException e) {
			log.warn("Seuil invalide ignoré pour {} -> {} : '{}'", userId, otherUserId, value);
			return null;
		}
	}
}
