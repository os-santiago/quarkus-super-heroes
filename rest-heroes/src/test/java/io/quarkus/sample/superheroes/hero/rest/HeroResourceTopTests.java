package io.quarkus.sample.superheroes.hero.rest;

import static io.restassured.RestAssured.*;
import static io.restassured.http.ContentType.JSON;
import static jakarta.ws.rs.core.Response.Status.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.anyInt;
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

	private static Hero hero(String name, int level) {
		var h = new Hero();
		h.setName(name);
		h.setLevel(level);
		return h;
	}

	@Test
	void defaultLimitIsFive() {
		when(this.heroService.findTopHeroes(5))
			.thenReturn(Uni.createFrom().item(List.of(hero("A", 9), hero("B", 4))));

		given()
			.when().get("/api/heroes/top")
			.then()
				.statusCode(OK.getStatusCode())
				.contentType(JSON)
				.body("$", hasSize(2))
				.body("level", contains(9, 4));

		verify(this.heroService).findTopHeroes(5);
	}

	@Test
	void explicitLimitIsPassedAndOrderKept() {
		when(this.heroService.findTopHeroes(3))
			.thenReturn(Uni.createFrom().item(List.of(hero("A", 9), hero("B", 7), hero("C", 2))));

		given()
			.queryParam("limit", 3)
			.when().get("/api/heroes/top")
			.then()
				.statusCode(OK.getStatusCode())
				.body("$", hasSize(3))
				.body("level", contains(9, 7, 2));

		verify(this.heroService).findTopHeroes(3);
	}

	@Test
	void limitBelowOneReturnsBadRequest() {
		given()
			.queryParam("limit", 0)
			.when().get("/api/heroes/top")
			.then()
				.statusCode(BAD_REQUEST.getStatusCode());

		verify(this.heroService, never()).findTopHeroes(anyInt());
	}

	@Test
	void emptyReturnsEmptyList() {
		when(this.heroService.findTopHeroes(5))
			.thenReturn(Uni.createFrom().item(List.<Hero>of()));

		given()
			.when().get("/api/heroes/top")
			.then()
				.statusCode(OK.getStatusCode())
				.body("$", empty());
	}
}
