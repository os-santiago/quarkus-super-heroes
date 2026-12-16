package io.quarkus.sample.superheroes.hero.rest;

import static io.restassured.RestAssured.*;
import static jakarta.ws.rs.core.Response.Status.*;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class HeroResourceTopRealDataTests {
	private static List<Integer> topLevels(Integer limit) {
		var request = given();
		if (limit != null) {
			request = request.queryParam("limit", limit);
		}
		return request
			.when().get("/api/heroes/top")
			.then()
				.statusCode(OK.getStatusCode())
				.extract().jsonPath().getList("level", Integer.class);
	}

	private static List<Integer> allLevels() {
		return get("/api/heroes")
			.then()
				.statusCode(OK.getStatusCode())
				.extract().jsonPath().getList("level", Integer.class);
	}

	@Test
	void explicitLimitReturnsHighestLevelsDescending() {
		var all = allLevels().stream().sorted(java.util.Comparator.reverseOrder()).toList();
		var expected = all.subList(0, Math.min(3, all.size()));

		assertThat(topLevels(3)).isEqualTo(expected);
	}

	@Test
	void defaultLimitIsFive() {
		var all = allLevels().stream().sorted(java.util.Comparator.reverseOrder()).toList();
		var expected = all.subList(0, Math.min(5, all.size()));

		assertThat(topLevels(null)).isEqualTo(expected);
	}
}
