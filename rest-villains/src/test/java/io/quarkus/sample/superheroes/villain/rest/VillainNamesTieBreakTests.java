package io.quarkus.sample.superheroes.villain.rest;

import static io.restassured.RestAssured.get;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;

import io.quarkus.sample.superheroes.villain.Villain;

@QuarkusTest
class VillainNamesTieBreakTests {
  private static Long insert(String name) {
    return QuarkusTransaction.requiringNew().call(() -> {
      var v = new Villain();
      v.name = name;
      v.level = 1;
      v.picture = "pic.png";
      v.powers = "powers";
      v.persist();
      return v.id;
    });
  }

  @Test
  void namesTyingCaseInsensitivelyAreOrderedById() {
    var ids = new ArrayList<Long>();

    try {
      // Inserted in this order, so ids ascend in this order. A case-sensitive or name-only sort would differ.
      ids.add(insert("TBX same"));
      ids.add(insert("tbx Same"));
      ids.add(insert("Tbx SAME"));

      List<String> names = get("/api/villains/names")
        .then()
          .statusCode(200)
          .extract().jsonPath().getList("$", String.class);

      assertThat(names.stream().filter(n -> n.equalsIgnoreCase("tbx same")).toList())
        .containsExactly("TBX same", "tbx Same", "Tbx SAME");

      var sorted = new ArrayList<>(names);
      sorted.sort(String.CASE_INSENSITIVE_ORDER);
      assertThat(names).isEqualTo(sorted);
    } finally {
      ids.forEach(id -> QuarkusTransaction.requiringNew().run(() -> Villain.deleteById(id)));
    }
  }
}
