package io.quarkus.sample.superheroes.villain.rest;

import static io.restassured.RestAssured.*;
import static jakarta.ws.rs.core.Response.Status.*;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Comparator;
import java.util.List;

import jakarta.ws.rs.core.MediaType;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

import io.quarkus.sample.superheroes.villain.Villain;

import io.restassured.common.mapper.TypeRef;

/**
 * Pagination tests running against the real database (service is not mocked).
 */
@QuarkusTest
class VillainPaginationDatabaseTests {
  private static List<Villain> fetch(String filter, Integer page, Integer size) {
    var spec = given();
    if (filter != null) {
      spec = spec.queryParam("name_filter", filter);
    }
    if (page != null) {
      spec = spec.queryParam("page", page);
    }
    if (size != null) {
      spec = spec.queryParam("size", size);
    }

    return spec.when().get("/api/villains")
      .then()
        .statusCode(OK.getStatusCode())
        .contentType(MediaType.APPLICATION_JSON)
        .extract().as(new TypeRef<List<Villain>>() {});
  }

  private static List<Long> sortedIds(List<Villain> villains) {
    return villains.stream().map(v -> v.id).sorted(Comparator.naturalOrder()).toList();
  }

  private static List<Long> ids(List<Villain> villains) {
    return villains.stream().map(v -> v.id).toList();
  }

  private static Long create(String name) {
    var v = new Villain();
    v.name = name;
    v.otherName = "Other " + name;
    v.level = 10;
    v.picture = "https://example.com/picture.png";
    v.powers = "some powers";

    var location = given()
      .body(v)
      .contentType(MediaType.APPLICATION_JSON)
      .when().post("/api/villains")
      .then().statusCode(CREATED.getStatusCode())
      .extract().header("Location");

    return Long.valueOf(location.substring(location.lastIndexOf('/') + 1));
  }

  private static void remove(Long id) {
    delete("/api/villains/{id}", id).then().statusCode(NO_CONTENT.getStatusCode());
  }

  @Test
  void pagesAreOrderedByIdAndDisjoint() {
    var expected = sortedIds(fetch(null, null, null));
    assertThat(expected).hasSizeGreaterThanOrEqualTo(6);

    var first = ids(fetch(null, 0, 3));
    var second = ids(fetch(null, 1, 3));

    assertThat(first).containsExactlyElementsOf(expected.subList(0, 3));
    assertThat(second).containsExactlyElementsOf(expected.subList(3, 6));
    assertThat(first).doesNotContainAnyElementsOf(second);
  }

  @Test
  void pageDefaultsToZeroWhenOnlySizeIsGiven() {
    var expected = sortedIds(fetch(null, null, null));

    assertThat(ids(fetch(null, null, 2))).containsExactlyElementsOf(expected.subList(0, 2));
  }

  @Test
  void pagePastTheEndReturnsEmptyArray() {
    assertThat(fetch(null, 100000, 100)).isEmpty();
  }

  @Test
  void paginationWithNameFilter() {
    var expected = sortedIds(fetch("Darth", null, null));
    assertThat(expected).hasSizeGreaterThanOrEqualTo(2);

    var first = fetch("Darth", 0, 1);
    var second = fetch("Darth", 1, 1);

    assertThat(ids(first)).containsExactly(expected.get(0));
    assertThat(ids(second)).containsExactly(expected.get(1));
    assertThat(first).allMatch(v -> v.name.toLowerCase().contains("darth"));
    assertThat(second).allMatch(v -> v.name.toLowerCase().contains("darth"));
    assertThat(fetch("Darth", 100000, 1)).isEmpty();
  }

  @Test
  void paginationWithNameFilterEscapesWildcards() {
    var underscoreId = create("Pgz_Test");
    var otherId = create("Pgzxxxx");
    var percentId = create("Pgz%Test");

    try {
      assertThat(ids(fetch("pgz_", 0, 10))).containsExactly(underscoreId);
      assertThat(ids(fetch("z%", 0, 10))).containsExactly(percentId);
      assertThat(ids(fetch("pgz", 0, 2))).containsExactly(underscoreId, otherId);
      assertThat(ids(fetch("pgz", 1, 2))).containsExactly(percentId);
      assertThat(ids(fetch("%", 0, 10))).containsExactly(percentId);
      assertThat(ids(fetch("_", 0, 10))).containsExactly(underscoreId);
    } finally {
      remove(underscoreId);
      remove(otherId);
      remove(percentId);
    }
  }
}
