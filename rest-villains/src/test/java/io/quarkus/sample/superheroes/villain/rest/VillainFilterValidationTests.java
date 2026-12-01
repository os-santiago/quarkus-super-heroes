package io.quarkus.sample.superheroes.villain.rest;

import static io.restassured.RestAssured.*;
import static io.restassured.http.ContentType.JSON;
import static jakarta.ws.rs.core.MediaType.TEXT_HTML;
import static jakarta.ws.rs.core.Response.Status.*;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;

@QuarkusTest
class VillainFilterValidationTests {

  @BeforeAll
  static void beforeAll() {
    RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
  }

  @Test
  void shouldReject257CharFilterOnApiEndpoint() {
    // 257 characters - should be rejected
    String longFilter = "a".repeat(257);
    
    given()
      .when()
        .queryParam("name_filter", longFilter)
        .get("/api/villains")
      .then()
        .statusCode(BAD_REQUEST.getStatusCode());
  }

  @Test
  void shouldReject257CharFilterOnUiEndpoint() {
    // 257 characters - should be rejected
    String longFilter = "a".repeat(257);
    
    given()
      .when()
        .queryParam("name_filter", longFilter)
        .get("/")
      .then()
        .statusCode(BAD_REQUEST.getStatusCode());
  }

  @Test
  void shouldAccept256CharFilterOnApiEndpoint() {
    // 256 characters - should be accepted
    String maxLengthFilter = "a".repeat(256);
    
    given()
      .when()
        .queryParam("name_filter", maxLengthFilter)
        .get("/api/villains")
      .then()
        .statusCode(OK.getStatusCode())
        .contentType(JSON);
  }

  @Test
  void shouldAccept256CharFilterOnUiEndpoint() {
    // 256 characters - should be accepted
    String maxLengthFilter = "a".repeat(256);
    
    given()
      .when()
        .queryParam("name_filter", maxLengthFilter)
        .get("/")
      .then()
        .statusCode(OK.getStatusCode())
        .contentType(TEXT_HTML);
  }

  @Test
  void shouldTreatBlankFilterAsNoFilterOnApiEndpoint() {
    // Get all villains with no filter
    var allVillains = given()
      .when()
        .get("/api/villains")
      .then()
        .statusCode(OK.getStatusCode())
        .contentType(JSON)
        .extract().body().jsonPath().getList("$");
    
    // Get villains with blank filter
    var villainsWithBlankFilter = given()
      .when()
        .queryParam("name_filter", "")
        .get("/api/villains")
      .then()
        .statusCode(OK.getStatusCode())
        .contentType(JSON)
        .extract().body().jsonPath().getList("$");
    
    // Should return the same number of villains
    assertThat(villainsWithBlankFilter).hasSameSizeAs(allVillains);
  }

  @Test
  void shouldTreatWhitespaceFilterAsNoFilterOnApiEndpoint() {
    // Get all villains with no filter
    var allVillains = given()
      .when()
        .get("/api/villains")
      .then()
        .statusCode(OK.getStatusCode())
        .contentType(JSON)
        .extract().body().jsonPath().getList("$");
    
    // Get villains with whitespace filter
    var villainsWithWhitespaceFilter = given()
      .when()
        .queryParam("name_filter", "   ")
        .get("/api/villains")
      .then()
        .statusCode(OK.getStatusCode())
        .contentType(JSON)
        .extract().body().jsonPath().getList("$");
    
    // Should return the same number of villains
    assertThat(villainsWithWhitespaceFilter).hasSameSizeAs(allVillains);
  }

  @Test
  void shouldTreatBlankFilterAsNoFilterOnUiEndpoint() {
    // Get all villains with no filter
    var allVillainsHtml = given()
      .when()
        .get("/")
      .then()
        .statusCode(OK.getStatusCode())
        .contentType(TEXT_HTML)
        .extract().body().asString();
    
    // Get villains with blank filter
    var villainsWithBlankFilterHtml = given()
      .when()
        .queryParam("name_filter", "")
        .get("/")
      .then()
        .statusCode(OK.getStatusCode())
        .contentType(TEXT_HTML)
        .extract().body().asString();
    
    // Should return the same HTML (or at least same length)
    assertThat(villainsWithBlankFilterHtml).hasSameSizeAs(allVillainsHtml);
  }

  @Test
  void shouldTreatWhitespaceFilterAsNoFilterOnUiEndpoint() {
    // Get all villains with no filter
    var allVillainsHtml = given()
      .when()
        .get("/")
      .then()
        .statusCode(OK.getStatusCode())
        .contentType(TEXT_HTML)
        .extract().body().asString();
    
    // Get villains with whitespace filter
    var villainsWithWhitespaceFilterHtml = given()
      .when()
        .queryParam("name_filter", "   ")
        .get("/")
      .then()
        .statusCode(OK.getStatusCode())
        .contentType(TEXT_HTML)
        .extract().body().asString();
    
    // Should return the same HTML (or at least same length)
    assertThat(villainsWithWhitespaceFilterHtml).hasSameSizeAs(allVillainsHtml);
  }
}
