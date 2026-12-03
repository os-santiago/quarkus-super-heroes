package io.quarkus.sample.superheroes.hero.rest;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.not;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class UIResourceXSSRegressionTest {

  @Test
  void xssPayloadIsProperlyEncodedInJavaScript() {
    // Test with XSS payload
    String xssPayload = "<img src=x onerror=alert(1)>";
    
    String responseBody = given()
      .queryParam("name_filter", xssPayload)
      .when()
      .get("/")
      .then()
      .statusCode(200)
      .extract()
      .asString();

    // Verify the JavaScript uses encodeURIComponent
    // The fix should use: let url = (nameFilter) ? "/?name_filter=" + encodeURIComponent(nameFilter) : "/"
    // This ensures user input is properly encoded before being used in the URL
    given()
      .queryParam("name_filter", xssPayload)
      .when()
      .get("/")
      .then()
      .statusCode(200)
      .body(containsString("encodeURIComponent(nameFilter)"));
  }

  @Test
  void xssPayloadDoesNotCreateRawConcatenation() {
    // Verify the vulnerable pattern is NOT present
    // The vulnerable code was: let url = (nameFilter) ? "/?name_filter=" + nameFilter : "/"
    String xssPayload = "<img src=x onerror=alert(1)>";
    
    given()
      .queryParam("name_filter", xssPayload)
      .when()
      .get("/")
      .then()
      .statusCode(200)
      // The vulnerable pattern should NOT be present (raw concatenation without encoding)
      .body(not(containsString("\"/?name_filter=\" + nameFilter")));
  }

  @Test
  void regularInputStillWorks() {
    // Verify normal filtering still works
    String normalInput = "Spider-Man";
    
    given()
      .queryParam("name_filter", normalInput)
      .when()
      .get("/")
      .then()
      .statusCode(200)
      .body(containsString("encodeURIComponent(nameFilter)"));
  }
}
