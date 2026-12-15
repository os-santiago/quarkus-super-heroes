package io.quarkus.sample.superheroes.villain.rest;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class VillainPictureValidationTests {
  private static Map<String, Object> body(String picture) {
    var m = new HashMap<String, Object>();
    m.put("name", "Picture Validator");
    m.put("level", 3);
    m.put("picture", picture);
    return m;
  }

  private static void post(String picture, int status) {
    given().body(body(picture)).contentType(JSON).accept(JSON)
      .when().post("/api/villains")
      .then().statusCode(status);
  }

  @Test
  void validHttpsPictureIsAccepted() {
    post("https://example.com/villain.png", 201);
  }

  @Test
  void nullPictureIsAccepted() {
    post(null, 201);
  }

  @Test
  void javascriptPictureIsRejected() {
    post("javascript:alert(1)", 400);
  }

  @Test
  void dataPictureIsRejected() {
    post("data:text/html,<script>alert(1)</script>", 400);
  }

  @Test
  void schemeRelativePictureIsRejected() {
    post("//evil.example", 400);
  }

  @Test
  void relativePictureIsRejected() {
    post("images/villain.png", 400);
  }

  @Test
  void tooLongPictureIsRejected() {
    var prefix = "https://example.com/";
    post(prefix + "a".repeat(2049 - prefix.length()), 400);
  }

  @Test
  void putWithJavascriptPictureIsRejected() {
    given().body(body("javascript:alert(1)")).contentType(JSON).accept(JSON)
      .when().put("/api/villains/1")
      .then().statusCode(400);
  }

  @Test
  void patchWithJavascriptPictureIsRejected() {
    given().body(Map.of("picture", "javascript:alert(1)")).contentType(JSON).accept(JSON)
      .when().patch("/api/villains/1")
      .then().statusCode(400);
  }
}
