package iut.r5a08.ms_proximity_detection.service;

import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

/**
 * Lecture des règles d'éloignement dans Redis.
 * <p>
 * Format (cf. sujet) :
 * <pre>
 * restricted:users:{userId}                     Set    : utilisateurs dont {userId} doit rester éloigné
 * restricted:threshold:{userId}:{otherUserId}   String : distance minimale en mètres
 *
 * SADD restricted:users:42 7
 * SET  restricted:threshold:42:7 100
 * </pre>
 * Une règle n'est vue que depuis l'utilisateur qui la porte : pour qu'un déplacement
 * de 7 soit aussi contrôlé, il faut également {@code SADD restricted:users:7 42}
 * (le seuil peut n'être défini que dans un sens, voir {@link #getThreshold}).
 */
@Repository
public class ProximityRuleRepository {

	private static final Logger log = LoggerFactory.getLogger(ProximityRuleRepository.class);

	static final String USERS_KEY_PREFIX = "restricted:users:";
	static final String THRESHOLD_KEY_PREFIX = "restricted:threshold:";

	private final StringRedisTemplate redis;

	public ProximityRuleRepository(StringRedisTemplate redis) {
		this.redis = redis;
	}

	/** @return les utilisateurs dont {@code userId} doit rester éloigné (jamais null) */
	public Set<String> getRestrictedUsers(String userId) {
		Set<String> members = redis.opsForSet().members(USERS_KEY_PREFIX + userId);
		return members != null ? members : Set.of();
	}

	/**
	 * @return le seuil en mètres pour le couple, en cherchant d'abord
	 *         {@code userId:otherUserId} puis {@code otherUserId:userId} ; null si absent ou invalide
	 */
	public Double getThreshold(String userId, String otherUserId) {
		String value = redis.opsForValue().get(THRESHOLD_KEY_PREFIX + userId + ":" + otherUserId);
		if (value == null) {
			value = redis.opsForValue().get(THRESHOLD_KEY_PREFIX + otherUserId + ":" + userId);
		}
		if (value == null) {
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
