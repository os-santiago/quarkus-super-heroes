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
class HeroResourceTopTests {
	@InjectMock
	HeroService heroService;

	private static Hero hero(int level) {
		var h = new Hero();
		h.setLevel(level);
		return h;
	}

	@Test
	void shouldUseDefaultLimitOfFive() {
		when(this.heroService.findTopHeroes(5))
			.thenReturn(Uni.createFrom().item(List.of(hero(9), hero(8), hero(7), hero(6), hero(5))));

		given()
			.when().get("/api/heroes/top")
			.then()
				.statusCode(OK.getStatusCode())
				.contentType(JSON)
				.body("$", hasSize(5))
				.body("level", contains(9, 8, 7, 6, 5));

		verify(this.heroService).findTopHeroes(5);
	}

	@Test
	void shouldUseExplicitLimit() {
		when(this.heroService.findTopHeroes(3))
			.thenReturn(Uni.createFrom().item(List.of(hero(9), hero(8), hero(7))));

		given()
			.queryParam("limit", 3)
			.when().get("/api/heroes/top")
			.then()
				.statusCode(OK.getStatusCode())
				.contentType(JSON)
				.body("$", hasSize(3))
				.body("level", contains(9, 8, 7));

		verify(this.heroService).findTopHeroes(3);
	}

	@Test
	void shouldReturnBadRequestForInvalidLimit() {
		given()
			.queryParam("limit", 0)
			.when().get("/api/heroes/top")
			.then()
				.statusCode(BAD_REQUEST.getStatusCode());

		verify(this.heroService, never()).findTopHeroes(anyInt());
	}

	@Test
	void shouldReturnEmptyListWhenNoHeroes() {
		when(this.heroService.findTopHeroes(5))
			.thenReturn(Uni.createFrom().item(List.<Hero>of()));

		given()
			.when().get("/api/heroes/top")
			.then()
				.statusCode(OK.getStatusCode())
				.contentType(JSON)
				.body("$", empty());
	}
}
