package io.quarkus.sample.superheroes.hero.rest;

import static io.restassured.RestAssured.*;
import static jakarta.ws.rs.core.Response.Status.*;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

/**
 * Runs against the real service and database (no mocks): the count must match the heroes returned by {@code GET /api/heroes}.
 */
@QuarkusTest
class HeroResourceMinLevelRealDataTests {
	private static List<Integer> levels() {
		return get("/api/heroes")
			.then()
				.statusCode(OK.getStatusCode())
				.extract().jsonPath().getList("level", Integer.class);
	}

	private static int count(String minLevel) {
		var request = given();

		if (minLevel != null) {
			request = request.queryParam("min_level", minLevel);
		}

		return request
			.when().get("/api/heroes/count")
			.then()
				.statusCode(OK.getStatusCode())
				.extract().jsonPath().getInt("count");
	}

	@Test
	void shouldCountHeroesAtOrAboveMinLevel() {
		var levels = levels();
		assertThat(levels).isNotEmpty();

		int max = levels.stream().mapToInt(Integer::intValue).max().orElseThrow();
		int min = levels.stream().mapToInt(Integer::intValue).min().orElseThrow();
		int middle = levels.stream().sorted().toList().get(levels.size() / 2);

		for (int n : List.of(0, min, middle, max, max + 1)) {
			int expected = (int) levels.stream().filter(l -> l >= n).count();
			assertThat(count(String.valueOf(n)))
				.as("count for min_level=%d", n)
				.isEqualTo(expected);
		}

		assertThat(count(String.valueOf(max + 1))).isZero();
	}

	@Test
	void shouldCountAllHeroesWithoutMinLevel() {
		assertThat(count(null)).isEqualTo(levels().size());
	}

	@Test
	void shouldRejectNegativeMinLevelWithRealService() {
		given()
			.queryParam("min_level", -1)
			.when().get("/api/heroes/count")
			.then()
				.statusCode(BAD_REQUEST.getStatusCode());
	}
}
