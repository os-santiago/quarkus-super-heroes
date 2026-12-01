package io.quarkus.sample.superheroes.hero.rest;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

/**
 * Regression tests for XSS vulnerability (CWE-79) in UIResource.
 * Tests that user-controlled values from URL parameters are properly encoded
 * before being inserted into the page.
 */
@QuarkusTest
class UIResourceXSSRegressionTests {

  @Test
  void nameFilterParameterIsEncodedInJavaScript() {
    // Test that the JavaScript code properly encodes the nameFilter parameter
    // before using it in a URL to prevent XSS attacks
    String xssPayload = "<img src=x onerror=alert(1)>";

    String htmlResponse = given()
      .queryParam("name_filter", xssPayload)
      .when()
      .get("/")
      .then()
      .statusCode(200)
      .contentType("text/html")
      // Verify that the JavaScript uses encodeURIComponent() to encode the parameter
      .body(containsString("encodeURIComponent(nameFilter)"))
      // Verify that the raw XSS payload does not appear unencoded in the page
      // (it should not create an img element that would execute the onerror handler)
      .body(not(containsString("<img src=x onerror=alert(1)>")))
      .extract()
      .asString();

    // Additional verification: ensure the vulnerable pattern is not present
    // The old vulnerable code was: "/?name_filter=" + nameFilter
    // The fixed code is: "/?name_filter=" + encodeURIComponent(nameFilter)
    if (htmlResponse.contains("\"/?name_filter=\" + nameFilter")) {
      throw new AssertionError("Vulnerable pattern detected: nameFilter is concatenated without encoding");
    }
  }

  @Test
  void scriptTagInNameFilterIsEncoded() {
    // Test with a different XSS payload to ensure encoding works for various cases
    String xssPayload = "<script>alert('XSS')</script>";

    given()
      .queryParam("name_filter", xssPayload)
      .when()
      .get("/")
      .then()
      .statusCode(200)
      .contentType("text/html")
      // Verify the JavaScript uses encodeURIComponent()
      .body(containsString("encodeURIComponent(nameFilter)"))
      // Verify the raw script tag does not appear in the response
      .body(not(containsString("<script>alert('XSS')</script>")));
  }

  @Test
  void javascriptUrlInNameFilterIsEncoded() {
    // Test with javascript: URL scheme
    String xssPayload = "javascript:alert(1)";

    given()
      .queryParam("name_filter", xssPayload)
      .when()
      .get("/")
      .then()
      .statusCode(200)
      .contentType("text/html")
      // Verify the JavaScript uses encodeURIComponent()
      .body(containsString("encodeURIComponent(nameFilter)"))
      // Verify the javascript: URL is not directly concatenated
      .body(not(containsString("\"/?name_filter=\" + \"javascript:alert(1)\"")));
  }
}
