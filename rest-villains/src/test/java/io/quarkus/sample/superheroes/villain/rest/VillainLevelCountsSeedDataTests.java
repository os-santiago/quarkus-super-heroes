package io.quarkus.sample.superheroes.villain.rest;

import static io.restassured.RestAssured.get;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class VillainLevelCountsSeedDataTests {
  private static List<Map<String, Object>> levelCounts() {
    return get("/api/villains/level-counts")
      .then().statusCode(200)
      .extract().jsonPath().getList("$");
  }

  private static long countFor(List<Map<String, Object>> items, int level) {
    return items.stream()
      .filter(i -> ((Number) i.get("level")).intValue() == level)
      .mapToLong(i -> ((Number) i.get("count")).longValue())
      .findFirst()
      .orElse(-1L);
  }

  @Test
  void itemsHaveExactlyLevelAndCountKeys() {
    for (var item : levelCounts()) {
      assertEquals(Set.of("level", "count"), item.keySet());
      assertTrue(item.get("level") instanceof Integer);
      assertTrue(item.get("count") instanceof Number);
    }
  }

  @Test
  void seedDataLevelCounts() {
    var items = levelCounts();
    assertTrue(items.size() >= 86);

    var first = items.get(0);
    assertEquals(15, ((Number) first.get("level")).intValue());
    assertEquals(1L, ((Number) first.get("count")).longValue());

    var last = items.get(items.size() - 1);
    assertEquals(618000000, ((Number) last.get("level")).intValue());
    assertEquals(1L, ((Number) last.get("count")).longValue());

    assertEquals(6L, countFor(items, 1000));
    assertEquals(4L, countFor(items, 1000000));
  }
}
