package io.quarkus.sample.superheroes.villain.rest;

import static io.restassured.RestAssured.*;
import static io.restassured.http.ContentType.*;
import static jakarta.ws.rs.core.Response.Status.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.virtual.ShouldNotPin;
import io.quarkus.test.junit.virtual.VirtualThreadUnit;

import io.quarkus.sample.superheroes.villain.Villain;
import io.quarkus.sample.superheroes.villain.service.VillainService;

import io.restassured.RestAssured;

@QuarkusTest
@VirtualThreadUnit
@ShouldNotPin
class VillainNameFilterValidationTests {

  @InjectMock
  VillainService villainService;

  @BeforeAll
  static void beforeAll() {
    RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
  }

  @Test
  void shouldReject257CharFilterOnApiEndpoint() {
    String filter257 = "a".repeat(257);

    given()
      .when()
        .queryParam("name_filter", filter257)
        .get("/api/villains")
      .then()
        .statusCode(BAD_REQUEST.getStatusCode());

    verifyNoInteractions(this.villainService);
  }

  @Test
  void shouldReject257CharFilterOnUIEndpoint() {
    String filter257 = "a".repeat(257);

    given()
      .when()
        .queryParam("name_filter", filter257)
        .get("/")
      .then()
        .statusCode(BAD_REQUEST.getStatusCode());

    verifyNoInteractions(this.villainService);
  }

  @Test
  void shouldAccept256CharFilterOnApiEndpoint() {
    String filter256 = "a".repeat(256);
    Villain villain = new Villain();
    villain.id = 1L;
    villain.name = "Test Villain";

    when(this.villainService.findAllVillainsHavingName(filter256))
      .thenReturn(List.of(villain));

    given()
      .when()
        .queryParam("name_filter", filter256)
        .get("/api/villains")
      .then()
        .statusCode(OK.getStatusCode())
        .contentType(JSON)
        .body("size()", is(1));

    verify(this.villainService).findAllVillainsHavingName(filter256);
    verifyNoMoreInteractions(this.villainService);
  }

  @Test
  void shouldAccept256CharFilterOnUIEndpoint() {
    String filter256 = "a".repeat(256);
    Villain villain = new Villain();
    villain.id = 1L;
    villain.name = "Test Villain";

    when(this.villainService.findAllVillainsHavingName(filter256))
      .thenReturn(List.of(villain));

    given()
      .when()
        .queryParam("name_filter", filter256)
        .get("/")
      .then()
        .statusCode(OK.getStatusCode());

    verify(this.villainService).findAllVillainsHavingName(filter256);
    verifyNoMoreInteractions(this.villainService);
  }

  @Test
  void shouldTreatBlankFilterAsNoFilterOnApiEndpoint() {
    Villain villain1 = new Villain();
    villain1.id = 1L;
    villain1.name = "Villain 1";
    Villain villain2 = new Villain();
    villain2.id = 2L;
    villain2.name = "Villain 2";
    List<Villain> allVillains = List.of(villain1, villain2);

    when(this.villainService.findAllVillains())
      .thenReturn(allVillains);

    var responseWithBlank = given()
      .when()
        .queryParam("name_filter", "")
        .get("/api/villains")
      .then()
        .statusCode(OK.getStatusCode())
        .contentType(JSON)
        .extract().body().jsonPath().getList(".", Villain.class);

    var responseWithoutFilter = given()
      .when()
        .get("/api/villains")
      .then()
        .statusCode(OK.getStatusCode())
        .contentType(JSON)
        .extract().body().jsonPath().getList(".", Villain.class);

    assertThat(responseWithBlank)
      .hasSize(2)
      .usingRecursiveComparison()
      .ignoringFieldsMatchingRegexes(".*_hibernate_.*")
      .isEqualTo(responseWithoutFilter);

    verify(this.villainService, times(2)).findAllVillains();
    verifyNoMoreInteractions(this.villainService);
  }

  @Test
  void shouldTreatWhitespaceFilterAsNoFilterOnApiEndpoint() {
    Villain villain1 = new Villain();
    villain1.id = 1L;
    villain1.name = "Villain 1";
    Villain villain2 = new Villain();
    villain2.id = 2L;
    villain2.name = "Villain 2";
    List<Villain> allVillains = List.of(villain1, villain2);

    when(this.villainService.findAllVillains())
      .thenReturn(allVillains);

    var responseWithWhitespace = given()
      .when()
        .queryParam("name_filter", "   ")
        .get("/api/villains")
      .then()
        .statusCode(OK.getStatusCode())
        .contentType(JSON)
        .extract().body().jsonPath().getList(".", Villain.class);

    var responseWithoutFilter = given()
      .when()
        .get("/api/villains")
      .then()
        .statusCode(OK.getStatusCode())
        .contentType(JSON)
        .extract().body().jsonPath().getList(".", Villain.class);

    assertThat(responseWithWhitespace)
      .hasSize(2)
      .usingRecursiveComparison()
      .ignoringFieldsMatchingRegexes(".*_hibernate_.*")
      .isEqualTo(responseWithoutFilter);

    verify(this.villainService, times(2)).findAllVillains();
    verifyNoMoreInteractions(this.villainService);
  }

  @Test
  void shouldTreatBlankFilterAsNoFilterOnUIEndpoint() {
    Villain villain1 = new Villain();
    villain1.id = 1L;
    villain1.name = "Villain 1";
    Villain villain2 = new Villain();
    villain2.id = 2L;
    villain2.name = "Villain 2";
    List<Villain> allVillains = List.of(villain1, villain2);

    when(this.villainService.findAllVillains())
      .thenReturn(allVillains);

    var responseWithBlank = given()
      .when()
        .queryParam("name_filter", "")
        .get("/")
      .then()
        .statusCode(OK.getStatusCode())
        .extract().body().asString();

    var responseWithoutFilter = given()
      .when()
        .get("/")
      .then()
        .statusCode(OK.getStatusCode())
        .extract().body().asString();

    assertThat(responseWithBlank).isEqualTo(responseWithoutFilter);

    verify(this.villainService, times(2)).findAllVillains();
    verifyNoMoreInteractions(this.villainService);
  }

  @Test
  void shouldTreatWhitespaceFilterAsNoFilterOnUIEndpoint() {
    Villain villain1 = new Villain();
    villain1.id = 1L;
    villain1.name = "Villain 1";
    Villain villain2 = new Villain();
    villain2.id = 2L;
    villain2.name = "Villain 2";
    List<Villain> allVillains = List.of(villain1, villain2);

    when(this.villainService.findAllVillains())
      .thenReturn(allVillains);

    var responseWithWhitespace = given()
      .when()
        .queryParam("name_filter", "   ")
        .get("/")
      .then()
        .statusCode(OK.getStatusCode())
        .extract().body().asString();

    var responseWithoutFilter = given()
      .when()
        .get("/")
      .then()
        .statusCode(OK.getStatusCode())
        .extract().body().asString();

    assertThat(responseWithWhitespace).isEqualTo(responseWithoutFilter);

    verify(this.villainService, times(2)).findAllVillains();
    verifyNoMoreInteractions(this.villainService);
  }
}
