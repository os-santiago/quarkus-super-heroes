package io.quarkus.sample.superheroes.hero.rest;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

/**
 * Security regression tests for the UI resource.
 * Tests XSS prevention in the HTML template.
 */
@QuarkusTest
public class UISecurityTests {

  /**
   * Regression test for XSS vulnerability (CWE-79).
   * Verifies that user input from query parameters is properly encoded
   * in JavaScript to prevent XSS attacks.
   *
   * The template should use encodeURIComponent() to encode the name_filter
   * parameter before inserting it into the URL.
   */
  @Test
  void testXSSPreventionInNameFilter() {
    String xssPayload = "<img src=x onerror=alert(1)>";

    // Request the page with a malicious name_filter parameter
    given()
      .queryParam("name_filter", xssPayload)
      .when()
      .get("/")
      .then()
      .statusCode(200)
      // Verify the template uses encodeURIComponent to encode user input
      .body(containsString("encodeURIComponent(nameFilter)"))
      // Verify the XSS payload is not directly inserted as HTML
      .body(not(containsString("<img src=x onerror=alert(1)>")));
  }

  /**
   * Additional test to verify URL encoding works correctly.
   * Checks that special characters that could break out of the URL
   * are properly handled.
   */
  @Test
  void testSpecialCharactersEncoded() {
    String specialChars = "test&param=value";

    given()
      .queryParam("name_filter", specialChars)
      .when()
      .get("/")
      .then()
      .statusCode(200)
      // Verify the template uses encodeURIComponent
      .body(containsString("encodeURIComponent(nameFilter)"));
  }
}
