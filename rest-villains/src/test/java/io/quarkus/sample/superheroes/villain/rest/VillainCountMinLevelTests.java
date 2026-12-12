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
 * Tests for the min_level query parameter of GET /api/villains/count.
 */
@QuarkusTest
class VillainCountMinLevelTests {
  private static List<Integer> levels() {
    return given()
      .when().get("/api/villains")
      .then().statusCode(OK.getStatusCode())
      .extract().jsonPath().getList("level", Integer.class);
  }

  @Test
  void countWithMinLevelMatchesListFilteredByLevel() {
    var levels = levels();
    int max = levels.stream().mapToInt(Integer::intValue).max().orElse(1);

    for (int n : new int[] { 0, 1, max, max + 1 }) {
      long expected = levels.stream().filter(l -> l >= n).count();

      given()
        .queryParam("min_level", n)
      .when()
        .get("/api/villains/count")
      .then()
        .statusCode(OK.getStatusCode())
        .contentType(JSON)
        .body("count", is((int) expected));
    }
  }

  @Test
  void countWithoutMinLevelReturnsAllVillains() {
    given()
      .when().get("/api/villains/count")
      .then()
        .statusCode(OK.getStatusCode())
        .contentType(JSON)
        .body("count", is(levels().size()));
  }

  @Test
  void negativeMinLevelReturnsBadRequest() {
    given()
      .queryParam("min_level", -1)
    .when()
      .get("/api/villains/count")
    .then()
      .statusCode(BAD_REQUEST.getStatusCode());
  }
}
