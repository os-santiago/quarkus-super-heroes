package io.quarkus.sample.superheroes.villain.rest;

import static io.restassured.RestAssured.get;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class VillainLevelCountsEndpointTests {
  private static List<Map<String, Object>> levelCounts() {
    return get("/api/villains/level-counts")
      .then().statusCode(200)
      .extract().jsonPath().getList("$");
  }

  @Test
  void levelCountsAreSortedAndUnique() {
    var items = levelCounts();
    assertFalse(items.isEmpty());
    int previous = Integer.MIN_VALUE;
    for (var item : items) {
      assertEquals(2, item.size());
      int level = ((Number) item.get("level")).intValue();
      assertTrue(level > previous);
      previous = level;
    }
  }

  @Test
  void countsSumToTotalCount() {
    long sum = levelCounts().stream().mapToLong(i -> ((Number) i.get("count")).longValue()).sum();
    long total = get("/api/villains/count").then().statusCode(200).extract().jsonPath().getLong("count");
    assertEquals(total, sum);
  }

  @Test
  void countMatchesVillainsByLevel() {
    for (var item : levelCounts()) {
      int level = ((Number) item.get("level")).intValue();
      int count = ((Number) item.get("count")).intValue();
      var villains = get("/api/villains/level/" + level).then().statusCode(200).extract().jsonPath().getList("$");
      assertEquals(count, villains.size());
    }
  }
}
