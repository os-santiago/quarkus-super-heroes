package io.quarkus.sample.superheroes.villain.rest;

import static io.restassured.RestAssured.get;
import static org.hamcrest.Matchers.containsString;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class HomePageVillainCountTests {
  @Test
  void homePageShowsVillainCountFromCountEndpoint() {
    long count = get("/api/villains/count")
      .then().statusCode(200)
      .extract().jsonPath().getLong("count");

    get("/")
      .then().statusCode(200)
      .body(containsString("<span id=\"villain-count\">" + count + "</span>"));
  }

  @Test
  void homePageCountIsRenderedOnEachRequest() {
    long count = get("/api/villains/count")
      .then().statusCode(200)
      .extract().jsonPath().getLong("count");

    for (int i = 0; i < 2; i++) {
      get("/")
        .then().statusCode(200)
        .body(containsString("id=\"villain-count\">" + count + "<"));
    }
  }
}
