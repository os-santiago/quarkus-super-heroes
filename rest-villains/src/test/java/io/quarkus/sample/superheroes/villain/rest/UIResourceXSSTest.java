package io.quarkus.sample.superheroes.villain.rest;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.virtual.ShouldNotPin;
import io.quarkus.test.junit.virtual.VirtualThreadUnit;

@QuarkusTest
@VirtualThreadUnit
@ShouldNotPin
class UIResourceXSSTest {

  @Test
  void testXSSProtectionInNameFilter() {
    // Test with XSS payload
    String xssPayload = "<img src=x onerror=alert(1)>";
    
    given()
      .queryParam("name_filter", xssPayload)
    .when()
      .get("/")
    .then()
      .statusCode(200)
      // Verify that the JavaScript uses encodeURIComponent to prevent XSS
      .body(containsString("encodeURIComponent(nameFilter)"))
      // Verify that the malicious script tag is not executable in the response
      .body(not(containsString("<img src=x onerror=alert(1)>")));
  }

  @Test
  void testNormalFilterStillWorks() {
    // Test with normal input to ensure functionality is preserved
    given()
      .queryParam("name_filter", "Darth Vader")
    .when()
      .get("/")
    .then()
      .statusCode(200)
      .body(containsString("encodeURIComponent(nameFilter)"));
  }
}
