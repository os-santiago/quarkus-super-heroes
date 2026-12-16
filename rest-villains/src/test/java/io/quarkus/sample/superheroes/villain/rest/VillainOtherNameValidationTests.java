package io.quarkus.sample.superheroes.villain.rest;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;
import static jakarta.ws.rs.core.Response.Status.BAD_REQUEST;
import static jakarta.ws.rs.core.Response.Status.CREATED;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;

import io.quarkus.sample.superheroes.villain.Villain;
import io.quarkus.sample.superheroes.villain.service.VillainService;

@QuarkusTest
class VillainOtherNameValidationTests {
  @InjectMock
  VillainService villainService;

  private static Map<String, Object> body(String otherName) {
    var map = new HashMap<String, Object>();
    map.put("name", "Super Chocolatine");
    map.put("level", 5);
    map.put("otherName", otherName);
    return map;
  }

  @Test
  void createAcceptsOtherNameOf255Characters() {
    var saved = new Villain();
    saved.id = 1L;
    when(this.villainService.persistVillain(any(Villain.class))).thenReturn(saved);

    given().contentType(JSON).body(body("a".repeat(255)))
      .when().post("/api/villains")
      .then().statusCode(CREATED.getStatusCode());
  }

  @Test
  void createAcceptsNullOtherName() {
    var saved = new Villain();
    saved.id = 1L;
    when(this.villainService.persistVillain(any(Villain.class))).thenReturn(saved);

    given().contentType(JSON).body(body(null))
      .when().post("/api/villains")
      .then().statusCode(CREATED.getStatusCode());
  }

  @Test
  void createRejectsOtherNameOf256Characters() {
    given().contentType(JSON).body(body("a".repeat(256)))
      .when().post("/api/villains")
      .then().statusCode(BAD_REQUEST.getStatusCode());
  }

  @Test
  void fullUpdateRejectsOtherNameOf256Characters() {
    given().contentType(JSON).body(body("a".repeat(256)))
      .when().put("/api/villains/{id}", 1)
      .then().statusCode(BAD_REQUEST.getStatusCode());
  }

  @Test
  void patchRejectsOtherNameOf256Characters() {
    var patch = new HashMap<String, Object>();
    patch.put("otherName", "a".repeat(256));

    given().contentType(JSON).body(patch)
      .when().patch("/api/villains/{id}", 1)
      .then().statusCode(BAD_REQUEST.getStatusCode());
  }
}
