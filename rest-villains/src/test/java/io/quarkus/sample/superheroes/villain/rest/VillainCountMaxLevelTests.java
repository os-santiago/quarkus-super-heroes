package io.quarkus.sample.superheroes.villain.rest;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;
import static jakarta.ws.rs.core.Response.Status.BAD_REQUEST;
import static jakarta.ws.rs.core.Response.Status.OK;
import static org.hamcrest.Matchers.is;

import java.util.List;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

/**
 * Tests for the max_level query parameter of GET /api/villains/count.
 */
@QuarkusTest
class VillainCountMaxLevelTests {
  private static List<Integer> levels() {
    return given()
      .when().get("/api/villains")
      .then().statusCode(OK.getStatusCode())
      .extract().jsonPath().getList("level", Integer.class);
  }

  @Test
  void countWithMaxLevelMatchesListFilteredByLevel() {
    var levels = levels();
    long expected = levels.stream().filter(l -> l <= 5).count();

    given()
      .queryParam("max_level", 5)
    .when()
      .get("/api/villains/count")
    .then()
      .statusCode(OK.getStatusCode())
      .contentType(JSON)
      .body("count", is((int) expected));
  }

  @Test
  void countWithMinAndMaxLevelCombine() {
    var levels = levels();
    long expected = levels.stream().filter(l -> l >= 2 && l <= 5).count();

    given()
      .queryParam("min_level", 2)
      .queryParam("max_level", 5)
    .when()
      .get("/api/villains/count")
    .then()
      .statusCode(OK.getStatusCode())
      .contentType(JSON)
      .body("count", is((int) expected));
  }

  @Test
  void countWithoutMaxLevelReturnsAllVillains() {
    given()
      .when().get("/api/villains/count")
      .then()
        .statusCode(OK.getStatusCode())
        .body("count", is(levels().size()));
  }

  @Test
  void negativeMaxLevelReturnsBadRequest() {
    given()
      .queryParam("max_level", -1)
    .when()
      .get("/api/villains/count")
    .then()
      .statusCode(BAD_REQUEST.getStatusCode());
  }

  @Test
  void maxLevelLowerThanMinLevelReturnsBadRequest() {
    given()
      .queryParam("min_level", 5)
      .queryParam("max_level", 2)
    .when()
      .get("/api/villains/count")
    .then()
      .statusCode(BAD_REQUEST.getStatusCode());
  }
}
