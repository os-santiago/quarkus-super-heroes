package io.quarkus.sample.superheroes.villain.rest;

import static io.restassured.RestAssured.*;
import static io.restassured.http.ContentType.*;
import static jakarta.ws.rs.core.Response.Status.*;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import io.quarkus.sample.superheroes.villain.api.model.Villain;
import io.quarkus.test.junit.QuarkusTest;

/**
 * Tests for the GET /api/villains/weakest endpoint.
 * Covers all acceptance criteria:
 * 1. Returns HTTP 200 with the villain having minimum level
 * 2. With tied levels, returns the one with lower id
 * 3. With no villains, returns HTTP 404
 */
@QuarkusTest
class VillainWeakestEndpointTests {

	/**
	 * Acceptance criterion 1: GET /api/villains/weakest returns HTTP 200 and a villain
	 * whose level equals the minimum level among GET /api/villains.
	 */
	@Test
	void testGetWeakestVillainReturnsMinimumLevel() {
		// Create villains with different levels
		Villain villain1 = new Villain();
		villain1.setName("Weak Villain");
		villain1.setLevel(2);

		Villain villain2 = new Villain();
		villain2.setName("Medium Villain");
		villain2.setLevel(5);

		Villain villain3 = new Villain();
		villain3.setName("Strong Villain");
		villain3.setLevel(10);

		// Create all villains
		String uri1 = given()
			.contentType(JSON)
			.body(villain1)
			.when().post("/api/villains")
			.then().statusCode(CREATED.getStatusCode())
			.extract().header("Location");

		String uri2 = given()
			.contentType(JSON)
			.body(villain2)
			.when().post("/api/villains")
			.then().statusCode(CREATED.getStatusCode())
			.extract().header("Location");

		String uri3 = given()
			.contentType(JSON)
			.body(villain3)
			.when().post("/api/villains")
			.then().statusCode(CREATED.getStatusCode())
			.extract().header("Location");

		// Get the weakest villain
		Villain weakest = get("/api/villains/weakest")
			.then()
			.statusCode(OK.getStatusCode())
			.contentType(JSON)
			.extract().as(Villain.class);

		// Verify it's the one with minimum level
		assertThat(weakest.getName()).isEqualTo("Weak Villain");
		assertThat(weakest.getLevel()).isEqualTo(2);

		// Verify by getting all villains and checking minimum level
		Villain[] allVillains = get("/api/villains")
			.then()
			.statusCode(OK.getStatusCode())
			.extract().as(Villain[].class);

		int minLevel = Integer.MAX_VALUE;
		for (Villain v : allVillains) {
			if (v.getLevel() < minLevel) {
				minLevel = v.getLevel();
			}
		}

		assertThat(weakest.getLevel()).isEqualTo(minLevel);

		// Clean up
		delete(uri1).then().statusCode(NO_CONTENT.getStatusCode());
		delete(uri2).then().statusCode(NO_CONTENT.getStatusCode());
		delete(uri3).then().statusCode(NO_CONTENT.getStatusCode());
	}

	/**
	 * Acceptance criterion 2: With two villains at the same lowest level,
	 * the one with the lower id is returned.
	 */
	@Test
	void testGetWeakestVillainWithTieReturnsLowerId() {
		// Create two villains with the same low level
		Villain villain1 = new Villain();
		villain1.setName("Tie Villain 1");
		villain1.setLevel(3);

		Villain villain2 = new Villain();
		villain2.setName("Tie Villain 2");
		villain2.setLevel(3);

		// Create villain1 first (will have lower id)
		String uri1 = given()
			.contentType(JSON)
			.body(villain1)
			.when().post("/api/villains")
			.then().statusCode(CREATED.getStatusCode())
			.extract().header("Location");

		Long id1 = Long.parseLong(uri1.substring(uri1.lastIndexOf('/') + 1));

		// Create villain2 second (will have higher id)
		String uri2 = given()
			.contentType(JSON)
			.body(villain2)
			.when().post("/api/villains")
			.then().statusCode(CREATED.getStatusCode())
			.extract().header("Location");

		Long id2 = Long.parseLong(uri2.substring(uri2.lastIndexOf('/') + 1));

		// Get the weakest villain
		Villain weakest = get("/api/villains/weakest")
			.then()
			.statusCode(OK.getStatusCode())
			.contentType(JSON)
			.extract().as(Villain.class);

		// Verify it's the one with lower id
		assertThat(weakest.getId()).isEqualTo(id1);
		assertThat(weakest.getName()).isEqualTo("Tie Villain 1");
		assertThat(weakest.getLevel()).isEqualTo(3);

		// Verify both have the same level
		assertThat(id1).isLessThan(id2);

		// Clean up
		delete(uri1).then().statusCode(NO_CONTENT.getStatusCode());
		delete(uri2).then().statusCode(NO_CONTENT.getStatusCode());
	}

	/**
	 * Acceptance criterion 3: With no villains,
	 * GET /api/villains/weakest returns HTTP 404.
	 */
	@Test
	void testGetWeakestVillainWithNoVillainsReturns404() {
		// Delete all villains first to ensure clean state
		delete("/api/villains")
			.then().statusCode(NO_CONTENT.getStatusCode());

		// Verify no villains exist
		Villain[] allVillains = get("/api/villains")
			.then()
			.statusCode(OK.getStatusCode())
			.extract().as(Villain[].class);

		assertThat(allVillains).isEmpty();

		// Get the weakest villain should return 404
		get("/api/villains/weakest")
			.then()
			.statusCode(NOT_FOUND.getStatusCode());
	}
}
