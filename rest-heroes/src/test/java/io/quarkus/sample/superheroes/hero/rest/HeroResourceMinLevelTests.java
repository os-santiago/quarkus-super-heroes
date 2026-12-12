package io.quarkus.sample.superheroes.hero.rest;

import static io.restassured.RestAssured.*;
import static io.restassured.http.ContentType.JSON;
import static jakarta.ws.rs.core.Response.Status.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;

import io.quarkus.sample.superheroes.hero.service.HeroService;

import io.smallrye.mutiny.Uni;

@QuarkusTest
class HeroResourceMinLevelTests {
	@InjectMock
	HeroService heroService;

	@Test
	void shouldCountHeroesWithMinLevel() {
		when(this.heroService.countHeroesWithMinLevel(5))
			.thenReturn(Uni.createFrom().item(3L));

		given()
			.queryParam("min_level", 5)
			.when().get("/api/heroes/count")
			.then()
				.statusCode(OK.getStatusCode())
				.contentType(JSON)
				.body("count", is(3));

		verify(this.heroService).countHeroesWithMinLevel(5);
		verifyNoMoreInteractions(this.heroService);
	}

	@Test
	void shouldCountAllHeroesWithoutMinLevel() {
		when(this.heroService.countHeroes())
			.thenReturn(Uni.createFrom().item(10L));

		get("/api/heroes/count")
			.then()
				.statusCode(OK.getStatusCode())
				.body("count", is(10));

		verify(this.heroService).countHeroes();
		verifyNoMoreInteractions(this.heroService);
	}

	@Test
	void shouldRejectNegativeMinLevel() {
		given()
			.queryParam("min_level", -1)
			.when().get("/api/heroes/count")
			.then()
				.statusCode(BAD_REQUEST.getStatusCode());

		verifyNoInteractions(this.heroService);
	}
}
