package io.quarkus.sample.superheroes.villain.rest;

import static io.restassured.RestAssured.*;
import static jakarta.ws.rs.core.Response.Status.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;

import io.quarkus.sample.superheroes.villain.Villain;
import io.quarkus.sample.superheroes.villain.service.VillainService;

@QuarkusTest
class VillainResourcePaginationTests {
  @InjectMock
  VillainService villainService;

  private static Villain villain(long id, String name) {
    var v = new Villain();
    v.id = id;
    v.name = name;
    v.otherName = "other";
    v.picture = "pic.png";
    v.powers = "powers";
    v.level = 5;
    return v;
  }

  @Test
  void shouldReturnAllWithoutPagination() {
    when(this.villainService.findAllVillains())
      .thenReturn(List.of(villain(1, "Villain A"), villain(2, "Villain B")));

    get("/api/villains")
      .then()
        .statusCode(OK.getStatusCode())
        .body("$.size()", is(2));

    verify(this.villainService).findAllVillains();
    verifyNoMoreInteractions(this.villainService);
  }

  @Test
  void shouldReturnFirstPage() {
    when(this.villainService.findVillainsPage(null, 0, 1))
      .thenReturn(List.of(villain(1, "Villain A")));

    given().queryParam("size", 1)
      .get("/api/villains")
      .then()
        .statusCode(OK.getStatusCode())
        .body("$.size()", is(1))
        .body("[0].id", is(1));

    verify(this.villainService).findVillainsPage(null, 0, 1);
    verifyNoMoreInteractions(this.villainService);
  }

  @Test
  void shouldReturnSecondPage() {
    when(this.villainService.findVillainsPage(null, 1, 1))
      .thenReturn(List.of(villain(2, "Villain B")));

    given().queryParam("page", 1).queryParam("size", 1)
      .get("/api/villains")
      .then()
        .statusCode(OK.getStatusCode())
        .body("$.size()", is(1))
        .body("[0].id", is(2));

    verify(this.villainService).findVillainsPage(null, 1, 1);
    verifyNoMoreInteractions(this.villainService);
  }

  @Test
  void shouldReturnEmptyPagePastEnd() {
    when(this.villainService.findVillainsPage(null, 5, 10))
      .thenReturn(List.of());

    given().queryParam("page", 5).queryParam("size", 10)
      .get("/api/villains")
      .then()
        .statusCode(OK.getStatusCode())
        .body("$.size()", is(0));

    verify(this.villainService).findVillainsPage(null, 5, 10);
    verifyNoMoreInteractions(this.villainService);
  }

  @Test
  void shouldPaginateWithNameFilter() {
    when(this.villainService.findVillainsPage("vill", 1, 2))
      .thenReturn(List.of(villain(3, "Villain C")));

    given().queryParam("name_filter", "vill").queryParam("page", 1).queryParam("size", 2)
      .get("/api/villains")
      .then()
        .statusCode(OK.getStatusCode())
        .body("$.size()", is(1))
        .body("[0].id", is(3));

    verify(this.villainService).findVillainsPage("vill", 1, 2);
    verifyNoMoreInteractions(this.villainService);
  }

  @Test
  void shouldRejectNegativePage() {
    given().queryParam("page", -1).queryParam("size", 5)
      .get("/api/villains")
      .then().statusCode(BAD_REQUEST.getStatusCode());

    verifyNoInteractions(this.villainService);
  }

  @Test
  void shouldRejectSizeZero() {
    given().queryParam("size", 0)
      .get("/api/villains")
      .then().statusCode(BAD_REQUEST.getStatusCode());

    verifyNoInteractions(this.villainService);
  }

  @Test
  void shouldRejectSizeTooLarge() {
    given().queryParam("size", 101)
      .get("/api/villains")
      .then().statusCode(BAD_REQUEST.getStatusCode());

    verifyNoInteractions(this.villainService);
  }
}
