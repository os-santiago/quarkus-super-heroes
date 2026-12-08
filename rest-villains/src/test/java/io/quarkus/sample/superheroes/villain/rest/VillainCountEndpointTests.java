package io.quarkus.sample.superheroes.villain.rest;

import static io.restassured.RestAssured.*;
import static io.restassured.http.ContentType.*;
import static jakarta.ws.rs.core.Response.Status.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

import io.restassured.RestAssured;

/**
 * Integration tests for the GET /api/villains/count endpoint.
 * Tests verify the acceptance criteria without mocks.
 * 
 * Note: These tests work with the data from import.sql (100 villains pre-loaded).
 * They verify the count endpoint behavior without modifying the database.
 */
@QuarkusTest
class VillainCountEndpointTests {

	@BeforeAll
	static void beforeAll() {
		RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
	}

	/**
	 * Acceptance criterion 1: GET /api/villains/count returns HTTP 200,
	 * content type JSON, and a count equal to the number of villains returned
	 * by GET /api/villains.
	 * 
	 * Note: import.sql pre-loads 100 villains, so we work with that data.
	 */
	@Test
	void shouldReturnCountMatchingGetAllVillains() {
		// Get the list of villains from GET /api/villains
		List<?> villainsList = get("/api/villains")
			.then()
				.statusCode(OK.getStatusCode())
				.contentType(JSON)
				.extract().jsonPath().getList("$");
		
		// Verify we have villains in the list (from import.sql)
		assertThat(villainsList)
			.isNotNull()
			.isNotEmpty();
		
		int villainsListSize = villainsList.size();
		
		// Get the count from GET /api/villains/count
		get("/api/villains/count")
			.then()
				.statusCode(OK.getStatusCode())
				.contentType(JSON)
				.body("count", is(villainsListSize));
	}

	/**
	 * Acceptance criterion 2: After creating a villain through POST /api/villains,
	 * count increases by one.
	 * 
	 * Note: We get the count before and after, without assuming a specific starting count.
	 */
	@Test
	void shouldIncrementCountAfterCreatingVillain() {
		// Get initial count
		long initialCount = get("/api/villains/count")
			.then()
				.statusCode(OK.getStatusCode())
				.contentType(JSON)
				.extract().jsonPath().getLong("count");
		
		// Verify we have a positive count
		assertThat(initialCount).isPositive();
		
		// Create a new villain via POST
		var newVillain = new io.quarkus.sample.superheroes.villain.api.model.Villain();
		newVillain.setName("Test Villain For Count");
		newVillain.setOtherName("TVFC");
		newVillain.setLevel(35);
		newVillain.setPicture("tvfc.png");
		newVillain.setPowers("count test power");
		
		given()
			.body(newVillain)
			.contentType(JSON)
			.accept(JSON)
		.when()
			.post("/api/villains")
		.then()
			.statusCode(CREATED.getStatusCode());
		
		// Get count after creation
		long countAfterCreation = get("/api/villains/count")
			.then()
				.statusCode(OK.getStatusCode())
				.contentType(JSON)
				.extract().jsonPath().getLong("count");
		
		// Verify count increased by one
		assertThat(countAfterCreation).isEqualTo(initialCount + 1);
	}

	/**
	 * Verify count endpoint returns proper JSON structure
	 */
	@Test
	void shouldReturnProperJsonStructure() {
		// Get count and verify JSON structure
		get("/api/villains/count")
			.then()
				.statusCode(OK.getStatusCode())
				.contentType(JSON)
				.body("$", hasKey("count"))
				.body("count", isA(Number.class))
				.body("count", greaterThan(0));
	}
}
