package io.quarkus.sample.superheroes.hero.rest;

import static io.restassured.RestAssured.*;
import static jakarta.ws.rs.core.Response.Status.*;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class HeroResourceMaxLevelRealDataTests {
	private static List<Integer> levels() {
		return get("/api/heroes")
			.then()
				.statusCode(OK.getStatusCode())
				.extract().jsonPath().getList("level", Integer.class);
	}

	private static int count(String name, Integer min, Integer max) {
		var request = given();
		if (name != null) {
			request = request.queryParam("name_filter", name);
		}
		if (min != null) {
			request = request.queryParam("min_level", min);
		}
		if (max != null) {
			request = request.queryParam("max_level", max);
		}
		return request
			.when().get("/api/heroes/count")
			.then()
				.statusCode(OK.getStatusCode())
				.extract().jsonPath().getInt("count");
	}

	@Test
	void shouldCountHeroesAtOrBelowMaxLevel() {
		var levels = levels();
		assertThat(levels).isNotEmpty();
		int max = levels.stream().mapToInt(Integer::intValue).max().orElseThrow();
		int middle = levels.stream().sorted().toList().get(levels.size() / 2);

		for (int n : List.of(0, middle, max, max + 1)) {
			assertThat(count(null, null, n)).isEqualTo((int) levels.stream().filter(l -> l <= n).count());
		}
	}

	@Test
	void shouldCountHeroesBetweenMinAndMaxLevel() {
		var levels = levels();
		int middle = levels.stream().sorted().toList().get(levels.size() / 2);

		assertThat(count(null, middle, middle)).isEqualTo((int) levels.stream().filter(l -> l == middle).count());
		assertThat(count(null, 0, middle)).isEqualTo((int) levels.stream().filter(l -> l <= middle).count());
	}

	@Test
	void shouldApplyNameFilterMinAndMaxLevelTogether() {
		var levels = levels();
		int middle = levels.stream().sorted().toList().get(levels.size() / 2);

		// every name contains the empty-ish letter filter only if it matches; compare against the unfiltered bounds
		int withName = count("a", middle, middle + 5);
		int withoutName = count(null, middle, middle + 5);
		assertThat(withName).isLessThanOrEqualTo(withoutName);
		assertThat(count("zzzz-no-such-hero", 0, middle + 5)).isZero();
	}

	@Test
	void shouldRejectNegativeMaxLevel() {
		given()
			.queryParam("max_level", -1)
			.when().get("/api/heroes/count")
			.then()
				.statusCode(BAD_REQUEST.getStatusCode());
	}

	@Test
	void shouldRejectMaxLevelLowerThanMinLevel() {
		given()
			.queryParam("min_level", 5)
			.queryParam("max_level", 4)
			.when().get("/api/heroes/count")
			.then()
				.statusCode(BAD_REQUEST.getStatusCode());
	}
}
