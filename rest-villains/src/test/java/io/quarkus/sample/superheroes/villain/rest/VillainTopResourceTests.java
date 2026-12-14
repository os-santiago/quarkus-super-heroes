package io.quarkus.sample.superheroes.villain.rest;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.sample.superheroes.villain.Villain;
import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class VillainTopResourceTests {
  private static final String TOP_URI = "/api/villains/top";

  @BeforeEach
  void clean() {
    QuarkusTransaction.requiringNew().run(() -> Villain.deleteAll());
  }

  @org.junit.jupiter.api.AfterEach
  void cleanAfter() {
    QuarkusTransaction.requiringNew().run(() -> Villain.deleteAll());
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
  void defaultLimitIsFive() {
    for (int i = 1; i <= 7; i++) {
      insert("Villain " + i, i);
    }

    given()
      .when().get(TOP_URI)
      .then()
      .statusCode(200)
      .body("$", hasSize(5))
      .body("name", contains("Villain 7", "Villain 6", "Villain 5", "Villain 4", "Villain 3"));
  }

  @Test
  void explicitLimit() {
    for (int i = 1; i <= 4; i++) {
      insert("Villain " + i, i);
    }

    given()
      .queryParam("limit", 2)
      .when().get(TOP_URI)
      .then()
      .statusCode(200)
      .body("name", contains("Villain 4", "Villain 3"));
  }

  @Test
  void tiesAreOrderedById() {
    insert("Tie A", 10);
    insert("Tie B", 10);
    insert("Tie C", 10);
    insert("Lower", 3);

    given()
      .queryParam("limit", 4)
      .when().get(TOP_URI)
      .then()
      .statusCode(200)
      .body("name", contains("Tie A", "Tie B", "Tie C", "Lower"));
  }

  @Test
  void limitZeroIsBadRequest() {
    given()
      .queryParam("limit", 0)
      .when().get(TOP_URI)
      .then()
      .statusCode(400);
  }

  @Test
  void limitFiftyOneIsBadRequest() {
    given()
      .queryParam("limit", 51)
      .when().get(TOP_URI)
      .then()
      .statusCode(400);
  }

  @Test
  void emptyDatabaseReturnsEmptyArray() {
    given()
      .when().get(TOP_URI)
      .then()
      .statusCode(200)
      .body("$", empty());
  }
}
