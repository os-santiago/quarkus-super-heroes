package io.quarkus.sample.superheroes.hero.rest;

import static io.restassured.RestAssured.*;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
public class HeroWeakestEndpointTests {
	@Test
	void weakestHasMinimumLevel() {
		List<Integer> levels = get("/api/heroes").then().statusCode(200).extract().jsonPath().getList("level", Integer.class);
		var expected = levels.stream().mapToInt(Integer::intValue).min().orElseThrow();

		var level = get("/api/heroes/weakest")
			.then().statusCode(200)
			.extract().jsonPath().getInt("level");

		assertThat(level).isEqualTo(expected);
	}
}
