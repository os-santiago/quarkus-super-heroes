package io.quarkus.sample.superheroes.villain.rest;

import static io.restassured.RestAssured.get;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;

import io.quarkus.sample.superheroes.villain.service.VillainService;

@QuarkusTest
class VillainNamesEmptyEndpointTests {
  @InjectMock
  VillainService villainService;

  @Test
  void shouldReturnEmptyArrayWhenNoVillains() {
    when(this.villainService.findVillainNames()).thenReturn(List.of());

    var body = get("/api/villains/names")
      .then()
        .statusCode(200)
        .body("$", empty())
        .extract().asString();

    org.assertj.core.api.Assertions.assertThat(body.replaceAll("\\s", "")).isEqualTo("[]");
  }
}
