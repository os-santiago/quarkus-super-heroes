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
    v.level = 5;
    return v;
  }

  @Test
  void noPaginationReturnsEverything() {
    when(this.villainService.findAllVillains())
      .thenReturn(List.of(villain(1, "Aaa"), villain(2, "Bbb"), villain(3, "Ccc")));

    get("/api/villains")
      .then().statusCode(OK.getStatusCode())
      .body("$", hasSize(3));

    verify(this.villainService).findAllVillains();
    verifyNoMoreInteractions(this.villainService);
  }

  @Test
  void firstPage() {
    when(this.villainService.findVillainsPage(null, 0, 2))
      .thenReturn(List.of(villain(1, "Aaa"), villain(2, "Bbb")));

    get("/api/villains?size=2")
      .then().statusCode(OK.getStatusCode())
      .body("$", hasSize(2))
      .body("[0].id", is(1))
      .body("[1].id", is(2));

    verify(this.villainService).findVillainsPage(null, 0, 2);
    verifyNoMoreInteractions(this.villainService);
  }

  @Test
  void secondPage() {
    when(this.villainService.findVillainsPage(null, 1, 2))
      .thenReturn(List.of(villain(3, "Ccc")));

    get("/api/villains?page=1&size=2")
      .then().statusCode(OK.getStatusCode())
      .body("$", hasSize(1))
      .body("[0].id", is(3));

    verify(this.villainService).findVillainsPage(null, 1, 2);
    verifyNoMoreInteractions(this.villainService);
  }

  @Test
  void pagePastTheEndIsEmpty() {
    when(this.villainService.findVillainsPage(null, 10, 2))
      .thenReturn(List.of());

    get("/api/villains?page=10&size=2")
      .then().statusCode(OK.getStatusCode())
      .body("$", hasSize(0));
  }

  @Test
  void paginationWithNameFilter() {
    when(this.villainService.findVillainsPage("a_b", 0, 5))
      .thenReturn(List.of(villain(7, "xa_bx")));

    get("/api/villains?name_filter=a_b&page=0&size=5")
      .then().statusCode(OK.getStatusCode())
      .body("$", hasSize(1))
      .body("[0].id", is(7));

    verify(this.villainService).findVillainsPage("a_b", 0, 5);
    verifyNoMoreInteractions(this.villainService);
  }

  @Test
  void negativePageIsBadRequest() {
    get("/api/villains?page=-1&size=2")
      .then().statusCode(BAD_REQUEST.getStatusCode());

    verifyNoInteractions(this.villainService);
  }

  @Test
  void zeroSizeIsBadRequest() {
    get("/api/villains?size=0")
      .then().statusCode(BAD_REQUEST.getStatusCode());

    verifyNoInteractions(this.villainService);
  }

  @Test
  void tooLargeSizeIsBadRequest() {
    get("/api/villains?size=101")
      .then().statusCode(BAD_REQUEST.getStatusCode());

    verifyNoInteractions(this.villainService);
  }
}
