package io.quarkus.sample.superheroes.villain.rest;

import static io.restassured.RestAssured.get;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.is;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class VillainNamesEndpointTests {
  @Test
  void shouldReturnSortedNamesMatchingSeedData() {
    List<String> names = get("/api/villains/names")
      .then()
        .statusCode(200)
        .extract().jsonPath().getList("$", String.class);

    // The shared database may have been mutated by other test classes, so the exact size is
    // asserted against /count (which is 100 with the untouched seed data), never more or fewer.
    int count = get("/api/villains/count")
      .then()
        .statusCode(200)
        .extract().jsonPath().getInt("count");
    assertThat(names).hasSize(count);
    assertThat(names.subList(0, 4))
      .containsExactly("Alan Sylvasta", "Alien Mefilas", "Arishem The Judge (Knullified)", "Aro");
    assertThat(names.get(names.size() - 1)).isEqualTo("Zor");

    var sorted = new ArrayList<>(names);
    sorted.sort(String.CASE_INSENSITIVE_ORDER);
    assertThat(names).isEqualTo(sorted);
  }

  @Test
  void shouldReturnLengthEqualToCount() {
    int count = get("/api/villains/count")
      .then()
        .statusCode(200)
        .extract().jsonPath().getInt("count");

    get("/api/villains/names")
      .then()
        .statusCode(200)
        .body("size()", is(count));
  }
}
