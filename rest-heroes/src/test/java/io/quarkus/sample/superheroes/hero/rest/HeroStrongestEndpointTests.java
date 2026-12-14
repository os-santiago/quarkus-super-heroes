package io.quarkus.sample.superheroes.hero.rest;

import static io.restassured.RestAssured.*;
import static io.restassured.http.ContentType.JSON;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
public class HeroStrongestEndpointTests {
	private static int maxLevel() {
		List<Integer> levels = get("/api/heroes").then().statusCode(200).extract().jsonPath().getList("level", Integer.class);
		return levels.stream().mapToInt(Integer::intValue).max().orElse(0);
	}

	private static String create(String name, int level) {
		return given()
			.contentType(JSON)
			.body("{\"name\":\"" + name + "\",\"level\":" + level + ",\"picture\":\"https://example.com/tie.png\",\"powers\":\"tie power\"}")
			.post("/api/heroes")
			.then().statusCode(201)
			.extract().header("Location");
	}

	@Test
	void strongestHasMaximumLevel() {
		var expected = maxLevel();

		var level = get("/api/heroes/strongest")
			.then().statusCode(200)
			.extract().jsonPath().getInt("level");

		assertThat(level).isEqualTo(expected);
	}

	@Test
	void tieReturnsLowestId() {
		var tieLevel = maxLevel() + 1;
		var uri1 = create("Tie Hero 1", tieLevel);
		var uri2 = create("Tie Hero 2", tieLevel);

		try {
			var id1 = get(uri1).then().statusCode(200).extract().jsonPath().getLong("id");
			var id2 = get(uri2).then().statusCode(200).extract().jsonPath().getLong("id");
			var expectedId = Math.min(id1, id2);

			var json = get("/api/heroes/strongest")
				.then().statusCode(200)
				.extract().jsonPath();

			assertThat(json.getLong("id")).isEqualTo(expectedId);
			assertThat(json.getInt("level")).isEqualTo(tieLevel);
		}
		finally {
			delete(uri1).then().statusCode(204);
			delete(uri2).then().statusCode(204);
		}
	}
}
