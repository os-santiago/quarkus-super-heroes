package io.quarkus.sample.superheroes.hero.rest;

import static io.restassured.RestAssured.*;
import static jakarta.ws.rs.core.Response.Status.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;

import io.quarkus.sample.superheroes.hero.service.HeroService;

import io.smallrye.mutiny.Uni;

@QuarkusTest
class HeroResourceNameFilterLengthTests {
	@InjectMock
	HeroService heroService;

	@Test
	void shouldRejectTooLongNameFilter() {
		given()
			.queryParam("name_filter", "a".repeat(257))
			.when().get("/api/heroes")
			.then()
				.statusCode(BAD_REQUEST.getStatusCode());

		verifyNoInteractions(this.heroService);
	}

	@Test
	void shouldAcceptMaxLengthNameFilter() {
		var filter = "a".repeat(256);

		when(this.heroService.findAllHeroesHavingName(anyString()))
			.thenReturn(Uni.createFrom().item(List.of()));

		given()
			.queryParam("name_filter", filter)
			.when().get("/api/heroes")
			.then()
				.statusCode(OK.getStatusCode());

		verify(this.heroService).findAllHeroesHavingName(filter);
		verifyNoMoreInteractions(this.heroService);
	}
}
