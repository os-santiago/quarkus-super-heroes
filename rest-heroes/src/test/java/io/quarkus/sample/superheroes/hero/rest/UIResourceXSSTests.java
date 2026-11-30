package io.quarkus.sample.superheroes.hero.rest;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

/**
 * Regression tests for XSS vulnerabilities in the UI resource.
 * These tests use RestAssured to fetch and validate HTML content,
 * ensuring no Playwright dependency is needed.
 */
@QuarkusTest
public class UIResourceXSSTests {

  @Test
  void shouldEncodeNameFilterParameterInJavaScript() {
    // Test with XSS payload
    String xssPayload = "<img src=x onerror=alert(1)>";
    
    String html = given()
      .queryParam("name_filter", xssPayload)
      .when()
        .get("/")
      .then()
        .statusCode(200)
        .extract()
        .asString();

    // The HTML should contain the encoded version in the script
    // encodeURIComponent('<img src=x onerror=alert(1)>') produces:
    // %3Cimg%20src%3Dx%20onerror%3Dalert(1)%3E
    assertThat(html)
      .as("The name_filter parameter should be URL-encoded in the JavaScript")
      .contains("encodeURIComponent");

    // The script should not contain the raw XSS payload
    assertThat(html)
      .as("The raw XSS payload should not appear in the script")
      .doesNotContain("<img src=x onerror=alert(1)>");

    // The HTML should not create an actual img element from the payload
    assertThat(html)
      .as("No img element should be created from the XSS payload")
      .doesNotContain("<img src=x");
  }

  @Test
  void shouldEncodeSpecialCharactersInNameFilter() {
    // Test with various special characters that need encoding
    String payload = "test&param=value<script>alert('xss')</script>";
    
    String html = given()
      .queryParam("name_filter", payload)
      .when()
        .get("/")
      .then()
        .statusCode(200)
        .extract()
        .asString();

    // The HTML should use encodeURIComponent function
    assertThat(html)
      .as("The script should use encodeURIComponent for URL encoding")
      .contains("encodeURIComponent");

    // The script tag from the payload should not be executable
    assertThat(html)
      .as("The script tag should not appear unescaped")
      .doesNotContain("<script>alert");
  }

  @Test
  void shouldHandleNormalInputCorrectly() {
    // Verify normal input still works
    String normalInput = "Spider-Man";
    
    String html = given()
      .queryParam("name_filter", normalInput)
      .when()
        .get("/")
      .then()
        .statusCode(200)
        .extract()
        .asString();

    // Should contain the encodeURIComponent function
    assertThat(html)
      .as("Normal input should still use encodeURIComponent")
      .contains("encodeURIComponent");

    // The filter box should be populated with the value
    assertThat(html)
      .as("The input should be set in the filter box")
      .contains("$(\"#filterByNameBox\").val");
  }
}
