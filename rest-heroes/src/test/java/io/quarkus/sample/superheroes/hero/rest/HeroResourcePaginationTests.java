package io.quarkus.sample.superheroes.hero.rest;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;

import io.quarkus.sample.superheroes.hero.Hero;
import io.quarkus.sample.superheroes.hero.service.HeroService;

import io.smallrye.mutiny.Uni;

@QuarkusTest
class HeroResourcePaginationTests {
	@InjectMock
	HeroService heroService;

	private static Hero hero(long id, String name) {
		var h = new Hero();
		h.setId(id);
		h.setName(name);
		h.setOtherName(name + " other");
		h.setPicture("pic.png");
		h.setPowers("powers");
		h.setLevel(10);
		return h;
	}

	@Test
	void noPaginationReturnsAll() {
		when(this.heroService.findAllHeroes())
			.thenReturn(Uni.createFrom().item(List.of(hero(1, "A"), hero(2, "B"), hero(3, "C"))));

		given().when().get("/api/heroes")
			.then().statusCode(200).body("$", hasSize(3));

		verify(this.heroService).findAllHeroes();
	}

	@Test
	void firstPage() {
		when(this.heroService.findAllHeroes(0, 2))
			.thenReturn(Uni.createFrom().item(List.of(hero(1, "A"), hero(2, "B"))));

		given().queryParam("size", 2).when().get("/api/heroes")
			.then().statusCode(200).body("$", hasSize(2)).body("[0].id", is(1)).body("[1].id", is(2));

		verify(this.heroService).findAllHeroes(0, 2);
	}

	@Test
	void secondPage() {
		when(this.heroService.findAllHeroes(1, 2))
			.thenReturn(Uni.createFrom().item(List.of(hero(3, "C"))));

		given().queryParam("page", 1).queryParam("size", 2).when().get("/api/heroes")
			.then().statusCode(200).body("$", hasSize(1)).body("[0].id", is(3));

		verify(this.heroService).findAllHeroes(1, 2);
	}

	@Test
	void pagePastTheEnd() {
		when(this.heroService.findAllHeroes(5, 2))
			.thenReturn(Uni.createFrom().item(List.of()));

		given().queryParam("page", 5).queryParam("size", 2).when().get("/api/heroes")
			.then().statusCode(200).body("$", hasSize(0));
	}

	@Test
	void paginationWithNameFilter() {
		when(this.heroService.findAllHeroesHavingName("A", 0, 1))
			.thenReturn(Uni.createFrom().item(List.of(hero(1, "A"))));

		given().queryParam("name_filter", "A").queryParam("size", 1).when().get("/api/heroes")
			.then().statusCode(200).body("$", hasSize(1)).body("[0].name", is("A"));

		verify(this.heroService).findAllHeroesHavingName("A", 0, 1);
	}

	@Test
	void negativePageIsBadRequest() {
		given().queryParam("page", -1).queryParam("size", 2).when().get("/api/heroes")
			.then().statusCode(400);

		verifyNoInteractions(this.heroService);
	}

	@Test
	void zeroSizeIsBadRequest() {
		given().queryParam("size", 0).when().get("/api/heroes")
			.then().statusCode(400);

		verifyNoInteractions(this.heroService);
	}

	@Test
	void tooLargeSizeIsBadRequest() {
		given().queryParam("size", 101).when().get("/api/heroes")
			.then().statusCode(400);

		verifyNoInteractions(this.heroService);
	}
}
