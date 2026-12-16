package io.quarkus.sample.superheroes.hero.rest;

import static io.restassured.RestAssured.given;
import static org.mockito.ArgumentMatchers.any;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import io.quarkus.sample.superheroes.hero.Hero;
import io.quarkus.sample.superheroes.hero.service.HeroService;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;

import io.restassured.http.ContentType;
import io.smallrye.mutiny.Uni;

@QuarkusTest
class HeroOtherNameValidationTests {
  @InjectMock
  HeroService heroService;

  private static Map<String, Object> body(String otherName) {
    var m = new HashMap<String, Object>();
    m.put("name", "Other Name Hero");
    m.put("otherName", otherName);
    m.put("level", 5);
    m.put("powers", "Flying");
    return m;
  }

  @Test
  void postTooLongRejected() {
    given()
      .contentType(ContentType.JSON)
      .body(body("a".repeat(256)))
      .when().post("/api/heroes")
      .then().statusCode(400);
  }

  @Test
  void putTooLongRejected() {
    given()
      .contentType(ContentType.JSON)
      .body(body("a".repeat(256)))
      .when().put("/api/heroes/1")
      .then().statusCode(400);
  }

  @Test
  void patchTooLongRejected() {
    given()
      .contentType(ContentType.JSON)
      .body(Map.of("otherName", "a".repeat(256)))
      .when().patch("/api/heroes/1")
      .then().statusCode(400);
  }

  @Test
  void postMaxLengthAccepted() {
    Mockito.when(this.heroService.persistHero(any())).thenReturn(Uni.createFrom().item(new Hero()));
    given()
      .contentType(ContentType.JSON)
      .body(body("a".repeat(255)))
      .when().post("/api/heroes")
      .then().statusCode(org.hamcrest.Matchers.not(400));
  }

  @Test
  void postNullAccepted() {
    Mockito.when(this.heroService.persistHero(any())).thenReturn(Uni.createFrom().item(new Hero()));
    given()
      .contentType(ContentType.JSON)
      .body(body(null))
      .when().post("/api/heroes")
      .then().statusCode(org.hamcrest.Matchers.not(400));
  }
}
