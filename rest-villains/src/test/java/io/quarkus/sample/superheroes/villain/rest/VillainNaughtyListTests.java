package io.quarkus.sample.superheroes.villain.rest;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.sample.superheroes.villain.Villain;
import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class VillainNaughtyListTests {
  private static final String PATH = "/api/villains/naughty-list";

  private java.util.List<Villain> snapshot = new java.util.ArrayList<>();

  @BeforeEach
  void wipe() {
    this.snapshot = QuarkusTransaction.requiringNew().call(() -> {
      var copies = new java.util.ArrayList<Villain>();
      for (Villain v : Villain.<Villain>listAll(io.quarkus.panache.common.Sort.by("id"))) {
        var c = new Villain();
        c.name = v.name; c.otherName = v.otherName; c.level = v.level; c.picture = v.picture; c.powers = v.powers;
        copies.add(c);
      }
      Villain.deleteAll();
      return copies;
    });
  }

  @AfterEach
  void restore() {
    QuarkusTransaction.requiringNew().run(() -> {
      Villain.deleteAll();
      this.snapshot.forEach(c -> c.persist());
    });
  }

  private static void seed(String name, int level) {
    QuarkusTransaction.requiringNew().run(() -> {
      var villain = new Villain();
      villain.name = name;
      villain.otherName = "Alias of " + name;
      villain.level = level;
      villain.persist();
    });
  }

  @Test
  void ordersByLevelDescendingThenNameAscending() {
    seed("Bbb", 5);
    seed("Ccc", 9);
    seed("Aaa", 5);

    given().when().get(PATH)
      .then().statusCode(200)
      .body("title", is("Naughty list"))
      .body("entries.rank", contains(1, 2, 3))
      .body("entries.name", contains("Ccc", "Aaa", "Bbb"))
      .body("entries.otherName", contains("Alias of Ccc", "Alias of Aaa", "Alias of Bbb"))
      .body("entries.level", contains(9, 5, 5));
  }

  @Test
  void defaultLimitIsFive() {
    for (int i = 1; i <= 7; i++) {
      seed("Vil" + i, i);
    }

    given().when().get(PATH)
      .then().statusCode(200)
      .body("entries", hasSize(5))
      .body("entries[0].level", is(7));
  }

  @Test
  void acceptsLowerBound() {
    seed("Aaa", 1);
    seed("Bbb", 2);

    given().queryParam("limit", 1).when().get(PATH)
      .then().statusCode(200)
      .body("entries", hasSize(1))
      .body("entries[0].name", is("Bbb"));
  }

  @Test
  void acceptsUpperBound() {
    for (int i = 1; i <= 26; i++) {
      seed("Vil" + i, i);
    }

    given().queryParam("limit", 25).when().get(PATH)
      .then().statusCode(200)
      .body("entries", hasSize(25))
      .body("entries[24].rank", is(25));
  }

  @Test
  void rejectsLimitBelowRange() {
    given().queryParam("limit", 0).when().get(PATH).then().statusCode(400);
  }

  @Test
  void rejectsLimitAboveRange() {
    given().queryParam("limit", 26).when().get(PATH).then().statusCode(400);
  }

  @Test
  void rejectsNonNumericLimit() {
    given().queryParam("limit", "abc").when().get(PATH).then().statusCode(400);
  }

  @Test
  void emptyDatabaseGivesEmptyEntries() {
    given().when().get(PATH)
      .then().statusCode(200)
      .body("title", is("Naughty list"))
      .body("entries", empty());
  }
}
