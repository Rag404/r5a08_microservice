package iut.r5a08.ms_proximity_detection.adapters.spi.redis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import iut.r5a08.ms_proximity_detection.domain.model.ProximityRule;

/**
 * Test de l'adaptateur Redis sans serveur : StringRedisTemplate est simulé.
 * (Mockito est réservé aux adaptateurs : le domaine est testé avec des fakes.)
 */
class RedisProximityRulesTest {

	private SetOperations<String, String> sets;
	private ValueOperations<String, String> values;
	private RedisProximityRules adapter;

	@BeforeEach
	@SuppressWarnings("unchecked")
	void setUp() {
		StringRedisTemplate redis = mock(StringRedisTemplate.class);
		sets = mock(SetOperations.class);
		values = mock(ValueOperations.class);
		when(redis.opsForSet()).thenReturn(sets);
		when(redis.opsForValue()).thenReturn(values);
		adapter = new RedisProximityRules(redis);
	}

	@Test
	void aucuneRegleSiLaCleNExistePas() {
		when(sets.members("restricted:users:42")).thenReturn(null);

		assertTrue(adapter.rulesFor("42").isEmpty());
	}

	@Test
	void litLeSeuilDansLeSensDeLaRegle() {
		when(sets.members("restricted:users:42")).thenReturn(Set.of("7"));
		when(values.get("restricted:threshold:42:7")).thenReturn("100");

		assertEquals(List.of(new ProximityRule("42", "7", 100.0)), adapter.rulesFor("42"));
	}

	@Test
	void litLeSeuilDansLAutreSensSiBesoin() {
		when(sets.members("restricted:users:7")).thenReturn(Set.of("42"));
		when(values.get("restricted:threshold:42:7")).thenReturn("100");

		assertEquals(List.of(new ProximityRule("7", "42", 100.0)), adapter.rulesFor("7"));
	}

	@Test
	void regleSansSeuilSiAucunSeuilNEstDefini() {
		when(sets.members("restricted:users:42")).thenReturn(Set.of("7"));

		assertEquals(List.of(new ProximityRule("42", "7", null)), adapter.rulesFor("42"));
	}

	@Test
	void regleSansSeuilSiLeSeuilEstInvalide() {
		when(sets.members("restricted:users:42")).thenReturn(Set.of("7"));
		when(values.get("restricted:threshold:42:7")).thenReturn("cent");

		assertEquals(List.of(new ProximityRule("42", "7", null)), adapter.rulesFor("42"));
	}
}
