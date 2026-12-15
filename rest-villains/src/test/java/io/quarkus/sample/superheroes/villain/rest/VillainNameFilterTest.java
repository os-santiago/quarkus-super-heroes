package io.quarkus.sample.superheroes.villain.rest;

import static io.restassured.RestAssured.*;
import static jakarta.ws.rs.core.Response.Status.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;

import jakarta.ws.rs.core.MediaType;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

import io.quarkus.sample.superheroes.villain.Villain;

import io.restassured.common.mapper.TypeRef;

import java.util.List;

/**
 * Tests for villain name filter with SQL wildcard escaping.
 * Tests the actual REST endpoint with database operations (not mocked).
 */
@QuarkusTest
class VillainNameFilterTest {

  @Test
  void shouldReturnEmptyListWhenNoVillainNameContainsPercent() {
    // The import.sql doesn't contain villains with % in their names
    // Search for % (URL encoded as %25 in real requests, but RestAssured handles it)
    var villains = given()
      .queryParam("name_filter", "%")
      .when()
        .get("/api/villains")
      .then()
        .statusCode(OK.getStatusCode())
        .contentType(MediaType.APPLICATION_JSON)
        .extract().as(new TypeRef<List<Villain>>() {});

    assertThat(villains)
      .isNotNull()
      .isEmpty();
  }

  @Test
  void shouldReturnEmptyListWhenNoVillainNameContainsUnderscore() {
    // The import.sql doesn't contain villains with _ in their names
    // Search for _
    var villains = given()
      .queryParam("name_filter", "_")
      .when()
        .get("/api/villains")
      .then()
        .statusCode(OK.getStatusCode())
        .contentType(MediaType.APPLICATION_JSON)
        .extract().as(new TypeRef<List<Villain>>() {});

    assertThat(villains)
      .isNotNull()
      .isEmpty();
  }

  @Test
  void shouldFindVillainWithUnderscoreInName() {
    // Create a villain with underscore in name via POST
    var drTest = new Villain();
    drTest.name = "Dr_Test";
    drTest.otherName = "Doctor Test";
    drTest.level = 50;
    drTest.picture = "https://example.com/picture.png";
    drTest.powers = "some powers";

    var drTestId = given()
      .body(drTest)
      .contentType(MediaType.APPLICATION_JSON)
      .when()
        .post("/api/villains")
      .then()
        .statusCode(CREATED.getStatusCode())
        .extract().header("Location");

    // Create a villain that would match if _ were treated as wildcard (Drxx matches Dr_ pattern)
    var drxx = new Villain();
    drxx.name = "Drxx";
    drxx.otherName = "Doctor XX";
    drxx.level = 60;
    drxx.picture = "https://example.com/picture.png";
    drxx.powers = "some powers";

    var drxxId = given()
      .body(drxx)
      .contentType(MediaType.APPLICATION_JSON)
      .when()
        .post("/api/villains")
      .then()
        .statusCode(CREATED.getStatusCode())
        .extract().header("Location");

    try {
      // Search for "Dr_" should match "Dr_Test" but NOT "Drxx"
      var villainsWithDrUnderscore = given()
        .queryParam("name_filter", "Dr_")
        .when()
          .get("/api/villains")
        .then()
          .statusCode(OK.getStatusCode())
          .contentType(MediaType.APPLICATION_JSON)
          .extract().as(new TypeRef<List<Villain>>() {});

      assertThat(villainsWithDrUnderscore)
        .isNotNull()
        .hasSizeGreaterThanOrEqualTo(1)
        .anyMatch(v -> "Dr_Test".equals(v.name))
        .noneMatch(v -> "Drxx".equals(v.name));

      // Search for "Dr_x" should NOT match "Drxx" (if _ were wildcard, it would)
      var villainsWithDrUnderscoreX = given()
        .queryParam("name_filter", "Dr_x")
        .when()
          .get("/api/villains")
        .then()
          .statusCode(OK.getStatusCode())
          .contentType(MediaType.APPLICATION_JSON)
          .extract().as(new TypeRef<List<Villain>>() {});

      assertThat(villainsWithDrUnderscoreX)
        .isNotNull()
        .noneMatch(v -> "Drxx".equals(v.name));
    } finally {
      // Clean up created villains
      if (drTestId != null) {
        var id = drTestId.substring(drTestId.lastIndexOf('/') + 1);
        delete("/api/villains/{id}", id).then().statusCode(NO_CONTENT.getStatusCode());
      }
      if (drxxId != null) {
        var id = drxxId.substring(drxxId.lastIndexOf('/') + 1);
        delete("/api/villains/{id}", id).then().statusCode(NO_CONTENT.getStatusCode());
      }
    }
  }

  @Test
  void shouldStillWorkWithNormalSubstringSearch() {
    // The import.sql has villains with "Darth" in their names
    // Search for "Darth" should match them
    var villains = given()
      .queryParam("name_filter", "Darth")
      .when()
        .get("/api/villains")
      .then()
        .statusCode(OK.getStatusCode())
        .contentType(MediaType.APPLICATION_JSON)
        .extract().as(new TypeRef<List<Villain>>() {});

    assertThat(villains)
      .isNotNull()
      .isNotEmpty()
      .allMatch(v -> v.name.toLowerCase().contains("darth"));
  }

  @Test
  void shouldBeCaseInsensitive() {
    // Test with existing data - search for "darth" in different cases
    var villainsLower = given()
      .queryParam("name_filter", "darth")
      .when()
        .get("/api/villains")
      .then()
        .statusCode(OK.getStatusCode())
        .contentType(MediaType.APPLICATION_JSON)
        .extract().as(new TypeRef<List<Villain>>() {});

    var villainsUpper = given()
      .queryParam("name_filter", "DARTH")
      .when()
        .get("/api/villains")
      .then()
        .statusCode(OK.getStatusCode())
        .contentType(MediaType.APPLICATION_JSON)
        .extract().as(new TypeRef<List<Villain>>() {});

    var villainsMixed = given()
      .queryParam("name_filter", "DaRtH")
      .when()
        .get("/api/villains")
      .then()
        .statusCode(OK.getStatusCode())
        .contentType(MediaType.APPLICATION_JSON)
        .extract().as(new TypeRef<List<Villain>>() {});

    // All three searches should return the same villains
    assertThat(villainsLower)
      .isNotNull()
      .isNotEmpty()
      .hasSameSizeAs(villainsUpper)
      .hasSameSizeAs(villainsMixed);
  }

  @Test
  void shouldReturnAllVillainsWhenFilterIsBlank() {
    // Get total count without filter
    var allVillains = given()
      .when()
        .get("/api/villains")
      .then()
        .statusCode(OK.getStatusCode())
        .contentType(MediaType.APPLICATION_JSON)
        .extract().as(new TypeRef<List<Villain>>() {});

    // Search with blank filter should return all
    var villainsWithBlank = given()
      .queryParam("name_filter", "  ")
      .when()
        .get("/api/villains")
      .then()
        .statusCode(OK.getStatusCode())
        .contentType(MediaType.APPLICATION_JSON)
        .extract().as(new TypeRef<List<Villain>>() {});

    assertThat(villainsWithBlank)
      .isNotNull()
      .hasSameSizeAs(allVillains);
  }
}
