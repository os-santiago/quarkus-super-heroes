package io.quarkus.sample.superheroes.hero.rest;

import static io.restassured.RestAssured.given;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class UIResourceNameFilterTests {
  @Test
  void filterOf256CharactersAccepted() {
    given()
      .queryParam("name_filter", "a".repeat(256))
      .when().get("/")
      .then().statusCode(200);
  }

  @Test
  void filterOf257CharactersRejected() {
    given()
      .queryParam("name_filter", "a".repeat(257))
      .when().get("/")
      .then().statusCode(400);
  }

  @Test
  void noFilterAccepted() {
    given()
      .when().get("/")
      .then().statusCode(200);
  }
}
