package io.quarkus.sample.superheroes.villain.rest;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.sample.superheroes.villain.Villain;
import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class VillainLevelEndpointTests {
  private static final String URI = "/api/villains/level/";
  private static final int MATCH_LEVEL = 90011;
  private static final int OTHER_LEVEL = 90013;
  private static final int EMPTY_LEVEL = 90012;

  @BeforeEach
  void clean() {
    removeOwnRows();
  }

  @AfterEach
  void cleanAfter() {
    removeOwnRows();
  }

  private static void removeOwnRows() {
    QuarkusTransaction.requiringNew().run(() -> Villain.delete("level in (?1, ?2, ?3)", MATCH_LEVEL, OTHER_LEVEL, EMPTY_LEVEL));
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
  void matchingVillainsAreOrderedByName() {
    insert("Zed Villain", MATCH_LEVEL);
    insert("Abe Villain", MATCH_LEVEL);
    insert("Other Villain", OTHER_LEVEL);

    given()
      .when().get(URI + MATCH_LEVEL)
      .then()
      .statusCode(200)
      .body("name", contains("Abe Villain", "Zed Villain"));
  }

  @Test
  void noMatchReturnsEmptyList() {
    insert("Only Villain", OTHER_LEVEL);

    given()
      .when().get(URI + EMPTY_LEVEL)
      .then()
      .statusCode(200)
      .body("$", empty());
  }

  @Test
  void levelZeroIsBadRequest() {
    given()
      .when().get(URI + 0)
      .then()
      .statusCode(400);
  }

  @Test
  void negativeLevelIsBadRequest() {
    given()
      .when().get(URI + -3)
      .then()
      .statusCode(400);
  }
}
