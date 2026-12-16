package io.quarkus.sample.superheroes.hero.rest;

import static io.restassured.RestAssured.*;
import static jakarta.ws.rs.core.Response.Status.*;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Comparator;
import java.util.List;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class HeroResourceTopRealDataTests {
	private static List<Integer> allLevels() {
		return get("/api/heroes")
			.then()
				.statusCode(OK.getStatusCode())
				.extract().jsonPath().getList("level", Integer.class);
	}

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

	@Test
	void shouldReturnTopThreeOrderedByLevelDescending() {
		var all = allLevels();
		assertThat(all).isNotEmpty();
		var expected = all.stream().sorted(Comparator.reverseOrder()).limit(3).toList();

		var top = topLevels(3);

		assertThat(top).hasSizeLessThanOrEqualTo(3);
		assertThat(top).isEqualTo(expected);
	}

	@Test
	void shouldDefaultToFiveOrderedByLevelDescending() {
		var expected = allLevels().stream().sorted(Comparator.reverseOrder()).limit(5).toList();

		var top = topLevels(null);

		assertThat(top).hasSizeLessThanOrEqualTo(5);
		assertThat(top).isEqualTo(expected);
	}

	@Test
	void shouldRejectLimitBelowOne() {
		given()
			.queryParam("limit", 0)
			.when().get("/api/heroes/top")
			.then()
				.statusCode(BAD_REQUEST.getStatusCode());
	}
}
