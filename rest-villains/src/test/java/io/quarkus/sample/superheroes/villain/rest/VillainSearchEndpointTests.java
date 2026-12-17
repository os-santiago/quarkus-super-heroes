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
class VillainSearchEndpointTests {
  private static final String SEARCH = "/api/villains/search";

  @BeforeEach
  @AfterEach
  void purge() {
    QuarkusTransaction.requiringNew().run(() -> Villain.delete("LOWER(name) like '%qzxsrch%'"));
  }

  private static void add(String name) {
    QuarkusTransaction.requiringNew().run(() -> {
      var v = new Villain();
      v.name = name;
      v.level = 7;
      v.picture = "pic.png";
      v.powers = "powers";
      v.persist();
    });
  }

  @Test
  void containsMatchIsOrderedByName() {
    add("Zeta QzxSrch");
    add("Alpha QzxSrch");
    add("Unrelated Person");

    given().queryParam("name", "QzxSrch")
      .when().get(SEARCH)
      .then().statusCode(200)
      .body("name", contains("Alpha QzxSrch", "Zeta QzxSrch"));
  }

  @Test
  void matchIgnoresCase() {
    add("Mixed QzxSrch Case");

    given().queryParam("name", "qZXsRCH")
      .when().get(SEARCH)
      .then().statusCode(200)
      .body("name", contains("Mixed QzxSrch Case"));
  }

  @Test
  void noMatchReturnsEmptyList() {
    add("Some QzxSrch One");

    given().queryParam("name", "qzxsrch-nothing-like-this")
      .when().get(SEARCH)
      .then().statusCode(200)
      .body("$", empty());
  }

  @Test
  void blankNameIsBadRequest() {
    given().queryParam("name", "   ")
      .when().get(SEARCH)
      .then().statusCode(400);
  }

  @Test
  void missingNameIsBadRequest() {
    given()
      .when().get(SEARCH)
      .then().statusCode(400);
  }
}
