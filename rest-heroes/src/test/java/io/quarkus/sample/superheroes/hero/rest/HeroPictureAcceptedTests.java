package io.quarkus.sample.superheroes.hero.rest;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.endsWith;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

import io.quarkus.sample.superheroes.hero.Hero;
import io.quarkus.sample.superheroes.hero.service.HeroService;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;

import io.restassured.http.ContentType;
import io.smallrye.mutiny.Uni;

@QuarkusTest
class HeroPictureAcceptedTests {
  @InjectMock
  HeroService heroService;

  private static Map<String, Object> body() {
    var m = new HashMap<String, Object>();
    m.put("name", "Picture Hero");
    m.put("otherName", "Other Hero");
    m.put("level", 5);
    m.put("powers", "Flying");
    return m;
  }

  private void mockPersist() {
    var saved = new Hero();
    saved.setId(42L);
    saved.setName("Picture Hero");
    Mockito.when(this.heroService.persistHero(ArgumentMatchers.any()))
      .thenReturn(Uni.createFrom().item(saved));
  }

  private void assertCreated(Map<String, Object> payload) {
    mockPersist();
    given()
      .contentType(ContentType.JSON)
      .body(payload)
      .when().post("/api/heroes")
      .then().statusCode(201)
      .header("Location", endsWith("/api/heroes/42"));
  }

  @Test
  void postValidHttpsAccepted() {
    var m = body();
    m.put("picture", "https://raw.githubusercontent.com/quarkusio/quarkus-super-heroes/characterdata/images/luke.jpg");
    assertCreated(m);
  }

  @Test
  void postValidHttpAccepted() {
    var m = body();
    m.put("picture", "http://example.com/hero.png");
    assertCreated(m);
  }

  @Test
  void postNullPictureAccepted() {
    var m = body();
    m.put("picture", null);
    assertCreated(m);
  }

  @Test
  void postAbsentPictureAccepted() {
    assertCreated(body());
  }

  @Test
  void postMaxLengthPictureAccepted() {
    var prefix = "https://example.com/";
    var m = body();
    m.put("picture", prefix + "a".repeat(2048 - prefix.length()));
    assertCreated(m);
  }
}
