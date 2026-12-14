package io.quarkus.sample.superheroes.hero.rest;

import static io.restassured.RestAssured.*;
import static jakarta.ws.rs.core.Response.Status.*;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

/**
 * Runs against the real service and database (no mocks).
 */
@QuarkusTest
class HeroResourceNameFilterRealDataTests {
	private static int count(String nameFilter, Integer minLevel) {
		var request = given().queryParam("name_filter", nameFilter);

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
	void shouldCountHeroesMatchingNameCaseInsensitively() {
		var names = get("/api/heroes").then().statusCode(OK.getStatusCode()).extract().jsonPath().getList("name", String.class);
		var levels = get("/api/heroes").then().statusCode(OK.getStatusCode()).extract().jsonPath().getList("level", Integer.class);
		assertThat(names).isNotEmpty();

		var first = names.get(0);
		var filter = first.substring(0, Math.min(3, first.length())).toUpperCase();
		var lower = filter.toLowerCase();

		int expected = (int) names.stream().filter(n -> n.toLowerCase().contains(lower)).count();
		assertThat(expected).isPositive();
		assertThat(count(filter, null)).isEqualTo(expected);

		int minLevel = levels.stream().mapToInt(Integer::intValue).max().orElseThrow();
		int expectedWithLevel = 0;
		for (int i = 0; i < names.size(); i++) {
			if (names.get(i).toLowerCase().contains(lower) && (levels.get(i) >= minLevel)) {
				expectedWithLevel++;
			}
		}
		assertThat(count(filter, minLevel)).isEqualTo(expectedWithLevel);
	}

	@Test
	void shouldTreatWildcardsLiterally() {
		var names = get("/api/heroes").then().statusCode(OK.getStatusCode()).extract().jsonPath().getList("name", String.class);

		for (var wildcard : List.of("%", "_", "\\")) {
			int expected = (int) names.stream().filter(n -> n.toLowerCase().contains(wildcard)).count();
			assertThat(count(wildcard, null)).as("count for %s", wildcard).isEqualTo(expected);
		}
	}
}
