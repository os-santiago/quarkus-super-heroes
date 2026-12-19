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
class VillainByPowerEndpointTests {
  private static final String BY_POWER = "/api/villains/by-power";

  @BeforeEach
  @AfterEach
  void purge() {
    QuarkusTransaction.requiringNew().run(() -> Villain.delete("LOWER(name) like '%qzxpow%'"));
  }

  private static void add(String name, String powers) {
    QuarkusTransaction.requiringNew().run(() -> {
      var v = new Villain();
      v.name = name;
      v.level = 7;
      v.picture = "pic.png";
      v.powers = powers;
      v.persist();
    });
  }

  @Test
  void matchesCaseInsensitivelyOrderedByName() {
    add("Zeta QzxPow", "Flight, Zzqxunique Power");
    add("Alpha QzxPow", "zzQXUNIQUE");
    add("Other QzxPow", "Flight");

    given().queryParam("power", "zZqXuNiQuE")
      .when().get(BY_POWER)
      .then().statusCode(200)
      .body("name", contains("Alpha QzxPow", "Zeta QzxPow"));

    given().queryParam("power", "zzqxunique")
      .when().get(BY_POWER)
      .then().statusCode(200)
      .body("name", contains("Alpha QzxPow", "Zeta QzxPow"));
  }

  @Test
  void sortedByNameAscending() {
    add("Zeta QzxPow", "qzxpowerword");
    add("Alpha QzxPow", "QZXPOWERWORD");

    given().queryParam("power", "QzxPowerWord")
      .when().get(BY_POWER)
      .then().statusCode(200)
      .body("name", contains("Alpha QzxPow", "Zeta QzxPow"));
  }

  @Test
  void wildcardsAreEscaped() {
    add("Wild QzxPow", "abc");
    add("Percent QzxPow", "qzxp0%end");
    add("Under QzxPow", "qzxp_end");
    add("Slash QzxPow", "qzxp\\end");

    given().queryParam("power", "%")
      .when().get(BY_POWER)
      .then().statusCode(200)
      .body("name", contains("Percent QzxPow"));

    given().queryParam("power", "qzxp_")
      .when().get(BY_POWER)
      .then().statusCode(200)
      .body("name", contains("Under QzxPow"));

    given().queryParam("power", "\\")
      .when().get(BY_POWER)
      .then().statusCode(200)
      .body("name", contains("Slash QzxPow"));
  }

  private static final String[] INVISIBLE = {
    "Dark Phoenix", "Darth Sidious", "Darth Vader", "Photon", "Scream (Carnage-Infested)",
    "The Man With The Upside Down Face", "Ultimate Kevin", "Vayne", "Yellow Lantern", "Zor"
  };

  @Test
  void seedDataInvisibility() {
    given().queryParam("power", "Invisibility")
      .when().get(BY_POWER)
      .then().statusCode(200)
      .body("size()", org.hamcrest.Matchers.is(10))
      .body("name", contains(INVISIBLE))
      .body("id", org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.notNullValue()))
      .body("level", org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.notNullValue()))
      .body("picture", org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.notNullValue()))
      .body("powers", org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.containsStringIgnoringCase("invisibility")));
  }

  @Test
  void seedDataInvisibilityMixedCase() {
    given().queryParam("power", "iNvIsIbIlItY")
      .when().get(BY_POWER)
      .then().statusCode(200)
      .body("name", contains(INVISIBLE));
  }

  @Test
  void noMatchReturnsEmptyList() {
    given().queryParam("power", "NoSuchPowerXyz")
      .when().get(BY_POWER)
      .then().statusCode(200)
      .body("$", empty());
  }

  @Test
  void missingPowerIsBadRequest() {
    given()
      .when().get(BY_POWER)
      .then().statusCode(400);
  }

  @Test
  void blankPowerIsBadRequest() {
    given().queryParam("power", "  ")
      .when().get(BY_POWER)
      .then().statusCode(400);
  }

  @Test
  void powerOf257CharactersIsBadRequest() {
    given().queryParam("power", "a".repeat(257))
      .when().get(BY_POWER)
      .then().statusCode(400);
  }

  @Test
  void powerOf256CharactersIsAccepted() {
    given().queryParam("power", "a".repeat(256))
      .when().get(BY_POWER)
      .then().statusCode(200)
      .body("$", empty());
  }
}
