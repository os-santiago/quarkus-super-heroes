package io.quarkus.sample.superheroes.villain.rest;

import static io.restassured.RestAssured.*;
import static io.restassured.http.ContentType.*;
import static jakarta.ws.rs.core.Response.Status.*;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.virtual.ShouldNotPin;
import io.quarkus.test.junit.virtual.VirtualThreadUnit;

import io.quarkus.sample.superheroes.villain.Villain;

@QuarkusTest
@VirtualThreadUnit
@ShouldNotPin
class VillainStrongestEndpointTests {

	@Test
	void testGetStrongestVillainReturnsMaxLevel() {
		// Acceptance criterion 1: GET /api/villains/strongest returns HTTP 200 with the villain whose level is the maximum in the database
		// Get all villains to find the actual maximum level
		var allVillains = given()
			.accept(JSON)
			.when().get("/api/villains")
			.then()
			.statusCode(OK.getStatusCode())
			.extract().as(Villain[].class);

		assertThat(allVillains).isNotEmpty();

		// Find the villain with max level (and lowest id if tie)
		var expectedStrongest = allVillains[0];
		for (var v : allVillains) {
			if (v.level > expectedStrongest.level ||
				(v.level.equals(expectedStrongest.level) && v.id < expectedStrongest.id)) {
				expectedStrongest = v;
			}
		}

		var strongest = get("/api/villains/strongest").then()
			.statusCode(OK.getStatusCode())
			.contentType(JSON)
			.extract().as(Villain.class);

		assertThat(strongest)
			.isNotNull()
			.extracting("id", "level")
			.containsExactly(expectedStrongest.id, expectedStrongest.level);
	}

	@Test
	void testGetStrongestVillainAfterCreatingHigherLevel() {
		// Acceptance criterion 2: after creating a villain with a level higher than any existing villain, GET /api/villains/strongest returns that villain
		// Get current strongest first
		var currentStrongest = get("/api/villains/strongest").then()
			.statusCode(OK.getStatusCode())
			.extract().as(Villain.class);

		var newVillain = new Villain();
		newVillain.name = "Ultra Powerful Villain";
		newVillain.level = currentStrongest.level + 1;
		newVillain.powers = "Unlimited power";

		var createdUri = given()
			.body(newVillain)
			.contentType(JSON)
			.accept(JSON)
			.when().post("/api/villains")
			.then()
			.statusCode(CREATED.getStatusCode())
			.extract().header("Location");

		assertThat(createdUri)
			.isNotNull();

		// Now get the strongest villain
		var strongest = get("/api/villains/strongest").then()
			.statusCode(OK.getStatusCode())
			.contentType(JSON)
			.extract().as(Villain.class);

		assertThat(strongest)
			.isNotNull()
			.extracting("name", "level")
			.containsExactly("Ultra Powerful Villain", currentStrongest.level + 1);

		// Clean up
		delete(createdUri).then().statusCode(NO_CONTENT.getStatusCode());
	}

	@Test
	void testGetStrongestVillainReturns404AfterDeleteAll() {
		// Acceptance criterion 3: after DELETE /api/villains, GET /api/villains/strongest returns HTTP 404
		delete("/api/villains").then()
			.statusCode(NO_CONTENT.getStatusCode());

		get("/api/villains/strongest").then()
			.statusCode(NOT_FOUND.getStatusCode());
	}

	@Test
	void testGetStrongestVillainWithTieReturnsLowestId() {
		// Acceptance criterion 5: when two villains share the highest level, returns the one with the lowest id
		// Get all villains to find the current max level
		var allVillains = given()
			.accept(JSON)
			.when().get("/api/villains")
			.then()
			.statusCode(OK.getStatusCode())
			.extract().as(Villain[].class);

		int maxLevel = 0;
		for (var v : allVillains) {
			if (v.level > maxLevel) {
				maxLevel = v.level;
			}
		}

		// Create two villains with the same high level
		var villain1 = new Villain();
		villain1.name = "Tie Villain 1";
		villain1.level = maxLevel + 1;
		villain1.powers = "Tied power";

		var villain2 = new Villain();
		villain2.name = "Tie Villain 2";
		villain2.level = maxLevel + 1; // Same level as villain1
		villain2.powers = "Tied power";

		// Create villain1 first (will have lower ID)
		var uri1 = given().body(villain1).contentType(JSON).when().post("/api/villains").then()
			.statusCode(CREATED.getStatusCode()).extract().header("Location");
		var id1 = Long.parseLong(uri1.substring(uri1.lastIndexOf('/') + 1));

		// Create villain2 second (will have higher ID)
		var uri2 = given().body(villain2).contentType(JSON).when().post("/api/villains").then()
			.statusCode(CREATED.getStatusCode()).extract().header("Location");
		var id2 = Long.parseLong(uri2.substring(uri2.lastIndexOf('/') + 1));

		// The strongest should be villain1 (lowest ID)
		var strongest = get("/api/villains/strongest").then()
			.statusCode(OK.getStatusCode())
			.extract().as(Villain.class);

		assertThat(strongest.id).isEqualTo(id1);
		assertThat(strongest.name).isEqualTo("Tie Villain 1");

		// Clean up
		delete(uri1).then().statusCode(NO_CONTENT.getStatusCode());
		delete(uri2).then().statusCode(NO_CONTENT.getStatusCode());
	}
}
