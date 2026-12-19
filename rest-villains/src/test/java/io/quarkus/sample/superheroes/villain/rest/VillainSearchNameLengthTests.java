package io.quarkus.sample.superheroes.villain.rest;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class VillainSearchNameLengthTests {
  private static final String SEARCH = "/api/villains/search";

  @Test
  void name257CharsIsBadRequest() {
    given().queryParam("name", "a".repeat(257))
      .when().get(SEARCH)
      .then().statusCode(400);
  }

  @Test
  void name256CharsIsAccepted() {
    given().queryParam("name", "a".repeat(256))
      .when().get(SEARCH)
      .then().statusCode(200)
      .body("$", empty());
  }

  @Test
  void openApiDeclaresMaxLength() {
    given().queryParam("format", "json")
      .when().get("/q/openapi")
      .then().statusCode(200)
      .body(containsString("longer than 256 characters"));
  }
}
