package io.quarkus.sample.superheroes.hero.rest;

import static io.restassured.RestAssured.get;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

/**
 * Tests to validate new visual enhancements in the Heroes UI.
 * Acceptance criteria:
 * - @QuarkusTest validate new css styles in resulting html
 * - @QuarkusTest validate new visual events are defined in resulting html
 */
@QuarkusTest
class UIResourceVisualEnhancementsTest {

  @Test
  void shouldContainVisualEnhancementsCssStyles() {
    var htmlContent = get("/").then()
      .statusCode(200)
      .extract()
      .asString();

    // Validate the presence of the visual enhancements style block
    assertThat(htmlContent)
      .contains("<style id=\"heroes-visual-enhancements\">")
      .withFailMessage("HTML should contain the visual enhancements style block");

    // Validate key CSS styles are present
    assertThat(htmlContent)
      .contains("scroll-behavior: smooth;")
      .withFailMessage("HTML should contain smooth scrolling style");

    assertThat(htmlContent)
      .contains("background: linear-gradient")
      .withFailMessage("HTML should contain gradient background style");

    assertThat(htmlContent)
      .contains("box-shadow: 0 10px 30px")
      .withFailMessage("HTML should contain card shadow style");

    assertThat(htmlContent)
      .contains("animation: fadeInUp 0.6s ease-out;")
      .withFailMessage("HTML should contain fadeInUp animation");

    assertThat(htmlContent)
      .contains("@keyframes fadeInUp")
      .withFailMessage("HTML should contain fadeInUp keyframes definition");

    assertThat(htmlContent)
      .contains(".pf-c-card:hover")
      .withFailMessage("HTML should contain card hover style");

    assertThat(htmlContent)
      .contains(".pf-c-table tbody tr:hover")
      .withFailMessage("HTML should contain table row hover style");

    assertThat(htmlContent)
      .contains("transform: scale(1.01);")
      .withFailMessage("HTML should contain scale transform on hover");

    assertThat(htmlContent)
      .contains(".pf-c-button::after")
      .withFailMessage("HTML should contain button ripple effect style");

    assertThat(htmlContent)
      .contains(".pf-c-search-input__text-input:focus")
      .withFailMessage("HTML should contain input focus style");
  }

  @Test
  void shouldContainVisualEventHandlers() {
    var htmlContent = get("/").then()
      .statusCode(200)
      .extract()
      .asString();

    // Validate the presence of enhanced visual event handlers
    assertThat(htmlContent)
      .contains("// Enhanced visual events")
      .withFailMessage("HTML should contain visual events comment");

    // Validate ripple effect event handler
    assertThat(htmlContent)
      .contains("$(\"#filterBtn\").on('click', function() {")
      .withFailMessage("HTML should contain button click event handler");

    assertThat(htmlContent)
      .contains("$(this).addClass('ripple');")
      .withFailMessage("HTML should contain ripple class addition");

    assertThat(htmlContent)
      .contains("setTimeout(() => $(this).removeClass('ripple'), 600);")
      .withFailMessage("HTML should contain ripple class removal with timeout");

    // Validate table row hover tracking event handler
    assertThat(htmlContent)
      .contains("// Add hover effects to table rows")
      .withFailMessage("HTML should contain hover effects comment");

    assertThat(htmlContent)
      .contains("$(\"#heroes-table tbody tr\").on('mouseenter', function() {")
      .withFailMessage("HTML should contain mouseenter event handler");

    assertThat(htmlContent)
      .contains("$(this).attr('data-hover', 'true');")
      .withFailMessage("HTML should set data-hover attribute to true on mouseenter");

    assertThat(htmlContent)
      .contains(".on('mouseleave', function() {")
      .withFailMessage("HTML should contain mouseleave event handler");

    assertThat(htmlContent)
      .contains("$(this).attr('data-hover', 'false');")
      .withFailMessage("HTML should set data-hover attribute to false on mouseleave");
  }

  @Test
  void shouldContainTransitionStyles() {
    var htmlContent = get("/").then()
      .statusCode(200)
      .extract()
      .asString();

    // Validate transition effects are defined
    assertThat(htmlContent)
      .contains("transition: all 0.3s ease")
      .withFailMessage("HTML should contain transition styles");

    assertThat(htmlContent)
      .contains("transition: transform 0.3s ease, box-shadow 0.3s ease")
      .withFailMessage("HTML should contain card transition styles");

    assertThat(htmlContent)
      .contains("transition: all 0.3s cubic-bezier")
      .withFailMessage("HTML should contain button transition with cubic-bezier easing");
  }

  @Test
  void shouldContainHoverEffectStyles() {
    var htmlContent = get("/").then()
      .statusCode(200)
      .extract()
      .asString();

    // Validate hover effects are defined
    assertThat(htmlContent)
      .contains("transform: translateY(-5px);")
      .withFailMessage("HTML should contain card translateY on hover");

    assertThat(htmlContent)
      .contains("background-color: rgba(102, 126, 234, 0.1) !important;")
      .withFailMessage("HTML should contain table row background color on hover");

    assertThat(htmlContent)
      .contains("box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);")
      .withFailMessage("HTML should contain button shadow on hover");
  }
}
