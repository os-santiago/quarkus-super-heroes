package io.quarkus.sample.superheroes.villain.rest;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

/**
 * Regression test for XSS vulnerability (CWE-79) in UIResource.
 * Verifies that user input is properly encoded before being used in JavaScript.
 */
@QuarkusTest
class UIXSSRegressionTest {

  @Test
  void testXSSProtectionInPerformSearchFunction() {
    // Fetch the HTML page
    String html = given()
      .when()
      .get("/")
      .then()
      .statusCode(200)
      .extract()
      .asString();

    // Verify that the JavaScript code properly encodes the nameFilter using encodeURIComponent
    // The vulnerable code was: let url = (nameFilter) ? "/?name_filter=" + nameFilter : "/"
    // The fixed code should be: let url = (nameFilter) ? "/?name_filter=" + encodeURIComponent(nameFilter) : "/"
    assertThat(html)
      .as("JavaScript should use encodeURIComponent to prevent XSS")
      .contains("encodeURIComponent(nameFilter)");

    // Verify that the vulnerable pattern (direct concatenation without encoding) is NOT present
    // We check that the specific vulnerable pattern is not there
    assertThat(html)
      .as("Should not have direct concatenation of nameFilter without encoding")
      .doesNotContain("\"/?name_filter=\" + nameFilter");
  }

  @Test
  void testXSSPayloadDoesNotExecute() {
    // Test with an XSS payload in the name_filter parameter
    String xssPayload = "<img src=x onerror=alert(1)>";
    
    String html = given()
      .queryParam("name_filter", xssPayload)
      .when()
      .get("/")
      .then()
      .statusCode(200)
      .extract()
      .asString();

    // The HTML should still contain the encodeURIComponent protection in the JavaScript
    assertThat(html)
      .as("JavaScript should still use encodeURIComponent even when XSS payload is in query param")
      .contains("encodeURIComponent(nameFilter)");

    // The raw XSS payload should not appear as executable HTML in the page
    // It should either be escaped or not present in a dangerous context
    // We verify that the script tag pattern is not creating a new img element
    assertThat(html)
      .as("XSS payload should not appear as raw HTML that could execute")
      .doesNotContain("<img src=x onerror=alert(1)>");
  }
}
