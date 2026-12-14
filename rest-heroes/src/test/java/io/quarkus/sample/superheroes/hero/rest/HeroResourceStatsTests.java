package io.quarkus.sample.superheroes.hero.rest;

import static io.restassured.RestAssured.*;
import static io.restassured.http.ContentType.JSON;
import static jakarta.ws.rs.core.Response.Status.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;

import io.quarkus.sample.superheroes.hero.Hero;
import io.quarkus.sample.superheroes.hero.service.HeroService;

import io.smallrye.mutiny.Uni;

@QuarkusTest
class HeroResourceStatsTests {
	@InjectMock
	HeroService heroService;

	private static Hero hero(int level) {
		var h = new Hero();
		h.setLevel(level);
		return h;
	}

	@Test
	void shouldComputeStatsForSeveralHeroes() {
		when(this.heroService.findAllHeroes())
			.thenReturn(Uni.createFrom().item(List.of(hero(2), hero(4), hero(9))));

		given()
			.when().get("/api/heroes/stats")
			.then()
				.statusCode(OK.getStatusCode())
				.contentType(JSON)
				.body("count", is(3))
				.body("minLevel", is(2))
				.body("maxLevel", is(9))
				.body("averageLevel", is(5.0f));
	}

	@Test
	void shouldReturnZerosWhenNoHeroes() {
		when(this.heroService.findAllHeroes())
			.thenReturn(Uni.createFrom().item(List.<Hero>of()));

		given()
			.when().get("/api/heroes/stats")
			.then()
				.statusCode(OK.getStatusCode())
				.contentType(JSON)
				.body("count", is(0))
				.body("minLevel", is(0))
				.body("maxLevel", is(0))
				.body("averageLevel", is(0.0f));
	}
}
