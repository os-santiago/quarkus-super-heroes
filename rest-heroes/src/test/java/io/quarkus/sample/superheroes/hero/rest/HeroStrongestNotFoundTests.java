package io.quarkus.sample.superheroes.hero.rest;

import static io.restassured.RestAssured.get;
import static jakarta.ws.rs.core.Response.Status.NOT_FOUND;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;

import io.quarkus.sample.superheroes.hero.service.HeroService;

import io.smallrye.mutiny.Uni;

@QuarkusTest
public class HeroStrongestNotFoundTests {
	@InjectMock
	HeroService heroService;

	@Test
	void shouldReturnNotFoundWhenNoHeroes() {
		when(this.heroService.findStrongestHero())
			.thenReturn(Uni.createFrom().nullItem());

		get("/api/heroes/strongest")
			.then()
			.statusCode(NOT_FOUND.getStatusCode());
	}
}
