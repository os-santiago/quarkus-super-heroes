package io.quarkus.sample.superheroes.villain.rest;

import static io.restassured.RestAssured.*;
import static jakarta.ws.rs.core.Response.Status.*;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;

import jakarta.ws.rs.core.MediaType;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

import io.quarkus.sample.superheroes.villain.Villain;

/**
 * Pagination tests against the real database (service not mocked).
 */
@QuarkusTest
class VillainRealPaginationTests {
  private static String create(String name) {
    var v = new Villain();
    v.name = name;
    v.otherName = "Other";
    v.level = 10;
    v.picture = "picture.png";
    v.powers = "some powers";

    var location = given()
      .body(v)
      .contentType(MediaType.APPLICATION_JSON)
      .when().post("/api/villains")
      .then().statusCode(CREATED.getStatusCode())
      .extract().header("Location");

    return location.substring(location.lastIndexOf('/') + 1);
  }

  private static List<String> names(String filter, int page, int size) {
    return given().queryParam("name_filter", filter).queryParam("page", page).queryParam("size", size)
      .get("/api/villains")
      .then().statusCode(OK.getStatusCode())
      .extract().jsonPath().getList("name", String.class);
  }

  @Test
  void shouldPageByIdWithSeededData() {
    List<Integer> first = given().queryParam("page", 0).queryParam("size", 3)
      .get("/api/villains")
      .then().statusCode(OK.getStatusCode())
      .extract().jsonPath().getList("id", Integer.class);
    List<Integer> second = given().queryParam("page", 1).queryParam("size", 3)
      .get("/api/villains")
      .then().statusCode(OK.getStatusCode())
      .extract().jsonPath().getList("id", Integer.class);

    assertThat(first).hasSize(3).isSorted();
    assertThat(second).hasSize(3).isSorted();
    assertThat(second.get(0)).isGreaterThan(first.get(2));
    assertThat(first).doesNotContainAnyElementsOf(second);
  }

  @Test
  void shouldReturnEmptyArrayPastTheEnd() {
    var ids = given().queryParam("page", 100000).queryParam("size", 100)
      .get("/api/villains")
      .then().statusCode(OK.getStatusCode())
      .extract().jsonPath().getList("id");
    assertThat(ids).isEmpty();
  }

  @Test
  void shouldPaginateWithEscapedNameFilter() {
    var ids = new ArrayList<String>();
    try {
      ids.add(create("Pgx%_A1"));
      ids.add(create("Pgx%_B2"));
      ids.add(create("Pgx%_C3"));
      // would match "pgx%_" if the wildcards were not escaped
      ids.add(create("Pgx12 decoy"));

      assertThat(names("pgx%_", 0, 2)).containsExactly("Pgx%_A1", "Pgx%_B2");
      assertThat(names("pgx%_", 1, 2)).containsExactly("Pgx%_C3");
      assertThat(names("pgx%_", 2, 2)).isEmpty();
    }
    finally {
      ids.forEach(id -> delete("/api/villains/{id}", id).then().statusCode(NO_CONTENT.getStatusCode()));
    }
  }

  @Test
  void shouldRejectInvalidValues() {
    given().queryParam("page", -1).get("/api/villains").then().statusCode(BAD_REQUEST.getStatusCode());
    given().queryParam("size", 0).get("/api/villains").then().statusCode(BAD_REQUEST.getStatusCode());
    given().queryParam("size", 101).get("/api/villains").then().statusCode(BAD_REQUEST.getStatusCode());
  }
}
