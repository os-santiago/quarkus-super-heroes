package io.quarkus.sample.superheroes.hero.rest;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

/**
 * Test to validate new visual enhancements in the Heroes UI:
 * - New CSS styles for improved user experience
 * - New visual events for interactive elements
 */
@QuarkusTest
class UIResourceVisualEnhancementsTest {

  @Test
  void validateNewCssStylesForRowEnhancement() {
    // Validate that the new hero-row-enhanced CSS class is defined
    given()
      .when()
      .get("/")
      .then()
      .statusCode(200)
      .body(containsString("hero-row-enhanced"))
      .body(containsString("transition: all 0.3s ease-in-out"));
  }

  @Test
  void validateHoverEffectStyles() {
    // Validate hover effect CSS is present in the HTML
    given()
      .when()
      .get("/")
      .then()
      .statusCode(200)
      .body(containsString("hero-row-enhanced:hover"))
      .body(containsString("background-color: #f0f0f0"))
      .body(containsString("transform: scale(1.01)"))
      .body(containsString("box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1)"));
  }

  @Test
  void validateSelectedRowHighlightStyles() {
    // Validate selected row CSS is present
    given()
      .when()
      .get("/")
      .then()
      .statusCode(200)
      .body(containsString("hero-row-selected"))
      .body(containsString("background-color: #e3f2fd"))
      .body(containsString("border-left: 4px solid #2196F3"));
  }

  @Test
  void validateFadeInAnimationStyles() {
    // Validate card fade-in animation is defined
    given()
      .when()
      .get("/")
      .then()
      .statusCode(200)
      .body(containsString("@keyframes fadeInUp"))
      .body(containsString("opacity: 0"))
      .body(containsString("transform: translateY(20px)"))
      .body(containsString("animation: fadeInUp 0.5s ease-out"));
  }

  @Test
  void validateRowClickEventIsAttached() {
    // Validate that row click event handler is defined
    given()
      .when()
      .get("/")
      .then()
      .statusCode(200)
      .body(containsString("attachRowClickEvents()"))
      .body(containsString("$('.hero-row-enhanced').off('click').on('click'"));
  }

  @Test
  void validateDoubleClickEventForPowersExpansion() {
    // Validate that double-click event handler is defined
    given()
      .when()
      .get("/")
      .then()
      .statusCode(200)
      .body(containsString("$('.hero-row-enhanced').off('dblclick').on('dblclick'"))
      .body(containsString("togglePowersExpandCollapse(heroId)"));
  }

  @Test
  void validateRowSelectionEventLogic() {
    // Validate that row selection event includes proper logic
    given()
      .when()
      .get("/")
      .then()
      .statusCode(200)
      .body(containsString("$('.hero-row-enhanced').removeClass('hero-row-selected')"))
      .body(containsString("$(this).addClass('hero-row-selected')"))
      .body(containsString("$(this).data('hero-id')"));
  }

  @Test
  void validateDataHeroIdAttributeInTableRows() {
    // Validate that table rows have the data-hero-id attribute
    given()
      .when()
      .get("/")
      .then()
      .statusCode(200)
      .body(containsString("data-hero-id="));
  }

  @Test
  void validateAllVisualEnhancementsArePresentTogether() {
    // Comprehensive test to ensure all enhancements are present
    String responseBody = given()
      .when()
      .get("/")
      .then()
      .statusCode(200)
      .extract()
      .asString();

    // Check CSS styles
    given()
      .when()
      .get("/")
      .then()
      .statusCode(200)
      .body(containsString("hero-row-enhanced"))
      .body(containsString("hero-row-selected"))
      .body(containsString("fadeInUp"))
      // Check visual events
      .body(containsString("attachRowClickEvents"))
      .body(containsString(".on('click'"))
      .body(containsString(".on('dblclick'"));
  }

  @Test
  void validateVisualEnhancementsWithFilteredResults() {
    // Validate that visual enhancements are present even with filtered results
    given()
      .queryParam("name_filter", "Spider-Man")
      .when()
      .get("/")
      .then()
      .statusCode(200)
      .body(containsString("hero-row-enhanced"))
      .body(containsString("attachRowClickEvents"))
      .body(containsString("data-hero-id="));
  }
}
