package io.quarkus.sample.superheroes.villain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class VillainToStringLogInjectionTests {
  private static Villain villain(String name, String otherName, String picture, String powers) {
    var v = new Villain();
    v.id = 1L;
    v.name = name;
    v.otherName = otherName;
    v.level = 5;
    v.picture = picture;
    v.powers = powers;
    return v;
  }

  @Test
  void powersCrLfNeutralized() {
    var s = villain("n", "o", "p", "Flight\r\nINFO forged entry").toString();
    assertThat(s).contains("powers='Flight__INFO forged entry'").doesNotContain("\r").doesNotContain("\n");
  }

  @Test
  void nameNeutralized() {
    assertThat(villain("a\rb\nc\r\nd", "o", "p", "w").toString())
      .isEqualTo("Villain{id=1, name='a_b_c__d', otherName='o', level=5, picture='p', powers='w'}");
  }

  @Test
  void otherNameNeutralized() {
    assertThat(villain("n", "a\rb\nc\r\nd", "p", "w").toString())
      .isEqualTo("Villain{id=1, name='n', otherName='a_b_c__d', level=5, picture='p', powers='w'}");
  }

  @Test
  void pictureNeutralized() {
    assertThat(villain("n", "o", "a\rb\nc\r\nd", "w").toString())
      .isEqualTo("Villain{id=1, name='n', otherName='o', level=5, picture='a_b_c__d', powers='w'}");
  }

  @Test
  void powersNeutralized() {
    assertThat(villain("n", "o", "p", "a\rb\nc\r\nd").toString())
      .isEqualTo("Villain{id=1, name='n', otherName='o', level=5, picture='p', powers='a_b_c__d'}");
  }

  @Test
  void nullFieldsRenderNull() {
    assertThat(villain(null, null, null, null).toString())
      .isEqualTo("Villain{id=1, name='null', otherName='null', level=5, picture='null', powers='null'}");
  }
}
