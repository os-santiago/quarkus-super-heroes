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
class HeroResourceNameFilterTests {
	@InjectMock
	HeroService heroService;

	@Test
	void shouldCountWithoutFilter() {
		when(this.heroService.countHeroes()).thenReturn(Uni.createFrom().item(10L));

		get("/api/heroes/count")
			.then()
				.statusCode(OK.getStatusCode())
				.body("count", is(10));

		verify(this.heroService).countHeroes();
		verifyNoMoreInteractions(this.heroService);
	}

	@Test
	void shouldCountMatchingFilter() {
		when(this.heroService.countHeroesHavingName("luke", null)).thenReturn(Uni.createFrom().item(2L));

		given()
			.queryParam("name_filter", "luke")
			.when().get("/api/heroes/count")
			.then()
				.statusCode(OK.getStatusCode())
				.contentType(JSON)
				.body("count", is(2));

		verify(this.heroService).countHeroesHavingName("luke", null);
		verifyNoMoreInteractions(this.heroService);
	}

	@Test
	void shouldCountFilterWithMinLevel() {
		when(this.heroService.countHeroesHavingName("luke", 5)).thenReturn(Uni.createFrom().item(1L));

		given()
			.queryParam("name_filter", "luke")
			.queryParam("min_level", 5)
			.when().get("/api/heroes/count")
			.then()
				.statusCode(OK.getStatusCode())
				.body("count", is(1));

		verify(this.heroService).countHeroesHavingName("luke", 5);
		verifyNoMoreInteractions(this.heroService);
	}

	@Test
	void shouldTreatBlankFilterAsNoFilter() {
		when(this.heroService.countHeroes()).thenReturn(Uni.createFrom().item(7L));

		given()
			.queryParam("name_filter", "   ")
			.when().get("/api/heroes/count")
			.then()
				.statusCode(OK.getStatusCode())
				.body("count", is(7));

		verify(this.heroService).countHeroes();
		verifyNoMoreInteractions(this.heroService);
	}

	@Test
	void shouldRejectTooLongFilter() {
		given()
			.queryParam("name_filter", "a".repeat(257))
			.when().get("/api/heroes/count")
			.then()
				.statusCode(BAD_REQUEST.getStatusCode());

		verifyNoInteractions(this.heroService);
	}
}
