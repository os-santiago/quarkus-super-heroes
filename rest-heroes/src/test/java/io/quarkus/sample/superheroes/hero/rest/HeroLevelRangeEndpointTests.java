package io.quarkus.sample.superheroes.hero.rest;

import static io.restassured.RestAssured.*;
import static jakarta.ws.rs.core.Response.Status.*;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class HeroLevelRangeEndpointTests {
	@Test
	void shouldReturnSortedHeroesInRange() {
		var path = given()
			.queryParam("min_level", 20)
			.queryParam("max_level", 30)
			.when().get("/api/heroes/level-range")
			.then()
				.statusCode(OK.getStatusCode())
				.extract().jsonPath();

		var levels = path.getList("level", Integer.class);
		assertThat(levels).isSorted().allMatch(l -> (l >= 20) && (l <= 30));
		assertThat(path.getList("name", String.class))
			.containsExactly("Baptiste", "Agent 711", "Sergeant Logan Walker", "Chewbacca", "Jack Harper");
	}

	@Test
	void shouldMatchCountForSingleLevel() {
		var levels = given()
			.queryParam("min_level", 1000)
			.queryParam("max_level", 1000)
			.when().get("/api/heroes/level-range")
			.then()
				.statusCode(OK.getStatusCode())
				.extract().jsonPath().getList("level", Integer.class);
		int count = given()
			.queryParam("min_level", 1000)
			.queryParam("max_level", 1000)
			.when().get("/api/heroes/count")
			.then()
				.statusCode(OK.getStatusCode())
				.extract().jsonPath().getInt("count");

		assertThat(levels).hasSize(count).allMatch(l -> l == 1000);
	}

	@Test
	void shouldReturnEmptyArrayWhenNoHeroInRange() {
		given()
			.queryParam("min_level", 1)
			.queryParam("max_level", 3)
			.when().get("/api/heroes/level-range")
			.then()
				.statusCode(OK.getStatusCode())
				.body("size()", org.hamcrest.Matchers.is(0));
	}

	@Test
	void shouldRejectInvalidRanges() {
		given().queryParam("min_level", 20)
			.when().get("/api/heroes/level-range")
			.then().statusCode(BAD_REQUEST.getStatusCode());
		given().queryParam("max_level", 30)
			.when().get("/api/heroes/level-range")
			.then().statusCode(BAD_REQUEST.getStatusCode());
		given().queryParam("min_level", -1).queryParam("max_level", 30)
			.when().get("/api/heroes/level-range")
			.then().statusCode(BAD_REQUEST.getStatusCode());
		given().queryParam("min_level", 30).queryParam("max_level", 20)
			.when().get("/api/heroes/level-range")
			.then().statusCode(BAD_REQUEST.getStatusCode());
	}
}
