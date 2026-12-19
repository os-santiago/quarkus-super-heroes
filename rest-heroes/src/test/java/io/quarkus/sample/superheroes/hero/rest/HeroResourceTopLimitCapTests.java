package io.quarkus.sample.superheroes.hero.rest;

import static io.restassured.RestAssured.*;
import static io.restassured.http.ContentType.JSON;
import static jakarta.ws.rs.core.Response.Status.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;

import io.quarkus.sample.superheroes.hero.Hero;
import io.quarkus.sample.superheroes.hero.service.HeroService;

import io.smallrye.mutiny.Uni;

@QuarkusTest
class HeroResourceTopLimitCapTests {
	@InjectMock
	HeroService heroService;

	@Test
	void shouldAcceptLimitOfFifty() {
		var heroes = new ArrayList<Hero>();
		for (int i = 0; i < 50; i++) {
			var h = new Hero();
			h.setLevel(100 - i);
			heroes.add(h);
		}
		when(this.heroService.findTopHeroes(50)).thenReturn(Uni.createFrom().item(heroes));

		given()
			.queryParam("limit", 50)
			.when().get("/api/heroes/top")
			.then()
				.statusCode(OK.getStatusCode())
				.contentType(JSON)
				.body("$", hasSize(50))
				.body("[0].level", is(100))
				.body("[49].level", is(51));
	}

	@Test
	void shouldRejectLimitOfFiftyOne() {
		given()
			.queryParam("limit", 51)
			.when().get("/api/heroes/top")
			.then()
				.statusCode(BAD_REQUEST.getStatusCode());

		verify(this.heroService, never()).findTopHeroes(anyInt());
	}

	@Test
	void shouldRejectIntegerMaxValueLimit() {
		given()
			.queryParam("limit", Integer.MAX_VALUE)
			.when().get("/api/heroes/top")
			.then()
				.statusCode(BAD_REQUEST.getStatusCode());

		verify(this.heroService, never()).findTopHeroes(anyInt());
	}
}
