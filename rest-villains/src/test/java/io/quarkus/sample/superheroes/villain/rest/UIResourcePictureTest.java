package io.quarkus.sample.superheroes.villain.rest;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;

import org.junit.jupiter.api.Test;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.sample.superheroes.villain.Villain;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.virtual.ShouldNotPin;
import io.quarkus.test.junit.virtual.VirtualThreadUnit;

@QuarkusTest
@VirtualThreadUnit
@ShouldNotPin
class UIResourcePictureTest {
  private static void store(String name, String picture) {
    QuarkusTransaction.requiringNew().run(() -> {
      Villain.delete("name", name);
      var v = new Villain();
      v.name = name;
      v.level = 5;
      v.picture = picture;
      v.persist();
    });
  }

  private static void remove(String name) {
    QuarkusTransaction.requiringNew().run(() -> Villain.delete("name", name));
  }

  @Test
  void javascriptPictureIsNotRendered() {
    var name = "PicJsVillain";
    store(name, "javascript:alert(1)");
    try {
      given().queryParam("name_filter", name).when().get("/").then()
        .statusCode(200)
        .body(containsString(name))
        .body(not(containsString("javascript:alert(1)")));
    }
    finally {
      remove(name);
    }
  }

  @Test
  void dataPictureIsNotRendered() {
    var name = "PicDataVillain";
    store(name, "data:text/html,PicPayload");
    try {
      given().queryParam("name_filter", name).when().get("/").then()
        .statusCode(200)
        .body(containsString(name))
        .body(not(containsString("data:text/html,PicPayload")));
    }
    finally {
      remove(name);
    }
  }

  @Test
  void httpsPictureIsRendered() {
    var name = "PicHttpsVillain";
    store(name, "https://example.com/pic.png");
    try {
      given().queryParam("name_filter", name).when().get("/").then()
        .statusCode(200)
        .body(containsString(name))
        .body(containsString("href=\"https://example.com/pic.png\""))
        .body(containsString("src=\"https://example.com/pic.png\""));
    }
    finally {
      remove(name);
    }
  }
}
