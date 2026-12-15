package io.quarkus.sample.superheroes.villain.rest;

import static io.restassured.RestAssured.*;
import static io.restassured.http.ContentType.*;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class VillainPictureValidationTests {
  private static final String VALID_URL = "https://raw.githubusercontent.com/quarkusio/quarkus-super-heroes/characterdata/images/x.jpg";

  private static Map<String, Object> body(String picture) {
    var m = new HashMap<String, Object>();
    m.put("name", "Picture Villain");
    m.put("level", 3);
    m.put("picture", picture);
    return m;
  }

  private static int post(String picture) {
    return given().body(body(picture)).contentType(JSON).accept(JSON)
      .when().post("/api/villains").statusCode();
  }

  private static int put(String picture) {
    return given().body(body(picture)).contentType(JSON).accept(JSON)
      .when().put("/api/villains/{id}", 1).statusCode();
  }

  private static int patch(String picture) {
    var m = new HashMap<String, Object>();
    m.put("picture", picture);
    return given().body(m).contentType(JSON).accept(JSON)
      .when().patch("/api/villains/{id}", 1).statusCode();
  }

  private static String longUrl(int length) {
    return "https://example.com/" + "a".repeat(length - "https://example.com/".length());
  }

  @Test
  void validHttpsUrlIsAccepted() {
    assertThat(post(VALID_URL)).isEqualTo(201);
  }

  @Test
  void nullPictureIsAccepted() {
    assertThat(post(null)).isEqualTo(201);
  }

  @Test
  void invalidPicturesAreRejectedOnAllWriteEndpoints() {
    String[] invalid = {
      "javascript:alert(1)",
      "data:text/html,<script>alert(1)</script>",
      "//evil.example",
      "/images/relative.png",
      longUrl(2049)
    };

    for (var picture : invalid) {
      assertThat(post(picture)).as("POST %s", picture).isEqualTo(400);
      assertThat(put(picture)).as("PUT %s", picture).isEqualTo(400);
      assertThat(patch(picture)).as("PATCH %s", picture).isEqualTo(400);
    }
  }
}
