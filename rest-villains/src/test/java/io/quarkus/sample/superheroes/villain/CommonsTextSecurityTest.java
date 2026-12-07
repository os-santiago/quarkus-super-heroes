package io.quarkus.sample.superheroes.villain;

import static org.assertj.core.api.Assertions.assertThat;

import org.apache.commons.text.StringSubstitutor;
import org.junit.jupiter.api.Test;

/**
 * Regression test for CVE-2022-42889 (commons-text 1.9 script injection vulnerability).
 * This test verifies that the script lookup is disabled by default.
 */
class CommonsTextSecurityTest {

  @Test
  void testScriptLookupDisabled() {
    // With commons-text 1.9, the script lookup is enabled by default and would evaluate the expression
    // With commons-text 1.10.0+, the script lookup is disabled by default and the expression is returned unchanged
    String input = "${script:javascript:1+1}";
    String result = StringSubstitutor.createInterpolator().replace(input);
    
    assertThat(result)
      .as("Script lookup should be disabled by default (CVE-2022-42889 fix)")
      .isEqualTo(input);
  }
}
