package io.quarkus.sample.superheroes.villain.rest;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.equalTo;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.sample.superheroes.villain.Villain;
import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class VillainLevelRangeEndpointTests {
  private static final String URI = "/api/villains/level-range";
  private static final int LOW_LEVEL = 90021;
  private static final int HIGH_LEVEL = 90022;
  private static final int OUTSIDE_LEVEL = 90030;

  @BeforeEach
  void clean() {
    removeOwnRows();
  }

  @AfterEach
  void cleanAfter() {
    removeOwnRows();
  }

  private static void removeOwnRows() {
    QuarkusTransaction.requiringNew().run(() -> Villain.delete("level in (?1, ?2, ?3)", LOW_LEVEL, HIGH_LEVEL, OUTSIDE_LEVEL));
  }

  private static void insert(String name, int level) {
    QuarkusTransaction.requiringNew().run(() -> {
      var v = new Villain();
      v.name = name;
      v.level = level;
      v.picture = "pic.png";
      v.powers = "powers";
      v.persist();
    });
  }

  @Test
  void seedDataRangeIsSortedByLevelThenId() {
    given()
      .queryParam("min_level", 20)
      .queryParam("max_level", 30)
      .when().get(URI)
      .then()
      .statusCode(200)
      .body("name", contains("Ran Haitani", "Ticci Toby", "Shriek", "Lauren Reed"))
      .body("level", everyItem(org.hamcrest.Matchers.allOf(
        org.hamcrest.Matchers.greaterThanOrEqualTo(20),
        org.hamcrest.Matchers.lessThanOrEqualTo(30))));
  }

  @Test
  void ownRowsAreSortedByLevelThenIdAndBoundsAreInclusive() {
    insert("Second Low", LOW_LEVEL);
    insert("High One", HIGH_LEVEL);
    insert("Third Low", LOW_LEVEL);
    insert("Outside", OUTSIDE_LEVEL);

    given()
      .queryParam("min_level", LOW_LEVEL)
      .queryParam("max_level", HIGH_LEVEL)
      .when().get(URI)
      .then()
      .statusCode(200)
      .body("name", contains("Second Low", "Third Low", "High One"));
  }

  @Test
  void rangeMatchesCountEndpoint() {
    var count = given()
      .queryParam("min_level", 1000)
      .queryParam("max_level", 1000)
      .when().get("/api/villains/count")
      .then()
      .statusCode(200)
      .extract().path("count");

    given()
      .queryParam("min_level", 1000)
      .queryParam("max_level", 1000)
      .when().get(URI)
      .then()
      .statusCode(200)
      .body("level", everyItem(equalTo(1000)))
      .body("size()", equalTo(((Number) count).intValue()));
  }

  @Test
  void noMatchReturnsEmptyList() {
    given()
      .queryParam("min_level", 1)
      .queryParam("max_level", 3)
      .when().get(URI)
      .then()
      .statusCode(200)
      .body("$", empty());
  }

  @Test
  void maxLevelMissingIsBadRequest() {
    given().queryParam("min_level", 20).when().get(URI).then().statusCode(400);
  }

  @Test
  void minLevelMissingIsBadRequest() {
    given().queryParam("max_level", 30).when().get(URI).then().statusCode(400);
  }

  @Test
  void negativeLevelIsBadRequest() {
    given().queryParam("min_level", -1).queryParam("max_level", 30).when().get(URI).then().statusCode(400);
  }

  @Test
  void maxBelowMinIsBadRequest() {
    given().queryParam("min_level", 30).queryParam("max_level", 20).when().get(URI).then().statusCode(400);
  }
}
