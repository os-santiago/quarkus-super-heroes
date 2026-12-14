package io.quarkus.sample.superheroes.hero.rest;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.not;

import java.util.HashMap;
import java.util.List;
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
class HeroPictureValidationTests {
  @InjectMock
  HeroService heroService;

  private static Map<String, Object> body(String picture) {
    var m = new HashMap<String, Object>();
    m.put("name", "Picture Hero");
    m.put("otherName", "Other Hero");
    m.put("level", 5);
    m.put("powers", "Flying");
    m.put("picture", picture);
    return m;
  }

  private static void assertPostStatus(String picture, int status) {
    given()
      .contentType(ContentType.JSON)
      .body(body(picture))
      .when().post("/api/heroes")
      .then().statusCode(status);
  }

  @Test
  void postJavascriptRejected() {
    assertPostStatus("javascript:alert(1)", 400);
  }

  @Test
  void postDataRejected() {
    assertPostStatus("data:text/html,<script>alert(1)</script>", 400);
  }

  @Test
  void postSchemeRelativeRejected() {
    assertPostStatus("//evil.example", 400);
  }

  @Test
  void postRelativePathRejected() {
    assertPostStatus("images/hero.png", 400);
  }

  @Test
  void postTooLongRejected() {
    var prefix = "https://example.com/";
    assertPostStatus(prefix + "a".repeat(2049 - prefix.length()), 400);
  }

  @Test
  void putJavascriptRejected() {
    given()
      .contentType(ContentType.JSON)
      .body(body("javascript:alert(1)"))
      .when().put("/api/heroes/1")
      .then().statusCode(400);
  }

  @Test
  void patchJavascriptRejected() {
    given()
      .contentType(ContentType.JSON)
      .body(Map.of("picture", "javascript:alert(1)"))
      .when().patch("/api/heroes/1")
      .then().statusCode(400);
  }

  @Test
  void uiDoesNotRenderStoredJavascriptPicture() {
    var hero = new Hero();
    hero.setName("Evil Hero");
    hero.setOtherName("Other");
    hero.setLevel(5);
    hero.setPowers("Flying");
    hero.setPicture("javascript:alert(1)");

    Mockito.when(this.heroService.findAllHeroes()).thenReturn(Uni.createFrom().item(List.of(hero)));

    given()
      .when().get("/")
      .then()
      .statusCode(200)
      .body(containsString("Evil Hero"))
      .body(not(containsString("javascript:alert(1)")));
  }
}
