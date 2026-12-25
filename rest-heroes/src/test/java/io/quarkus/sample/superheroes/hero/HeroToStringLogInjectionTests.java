package io.quarkus.sample.superheroes.hero;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class HeroToStringLogInjectionTests {
  private static Hero hero(String name, String otherName, String picture, String powers) {
    var h = new Hero();
    h.setId(1L);
    h.setName(name);
    h.setOtherName(otherName);
    h.setLevel(5);
    h.setPicture(picture);
    h.setPowers(powers);
    return h;
  }

  @Test
  void powersCrLfNeutralized() {
    var s = hero("n", "o", "p", "Flight\r\nINFO forged entry").toString();
    assertThat(s).contains("powers='Flight__INFO forged entry'").doesNotContain("\r").doesNotContain("\n");
  }

  @Test
  void nameNeutralized() {
    assertThat(hero("a\rb\nc\r\nd", "o", "p", "w").toString())
      .isEqualTo("Hero{id=1, name='a_b_c__d', otherName='o', level=5, picture='p', powers='w'}");
  }

  @Test
  void otherNameNeutralized() {
    assertThat(hero("n", "a\rb\nc\r\nd", "p", "w").toString())
      .isEqualTo("Hero{id=1, name='n', otherName='a_b_c__d', level=5, picture='p', powers='w'}");
  }

  @Test
  void pictureNeutralized() {
    assertThat(hero("n", "o", "a\rb\nc\r\nd", "w").toString())
      .isEqualTo("Hero{id=1, name='n', otherName='o', level=5, picture='a_b_c__d', powers='w'}");
  }

  @Test
  void powersNeutralized() {
    assertThat(hero("n", "o", "p", "a\rb\nc\r\nd").toString())
      .isEqualTo("Hero{id=1, name='n', otherName='o', level=5, picture='p', powers='a_b_c__d'}");
  }

  @Test
  void nullFieldsRenderNull() {
    assertThat(hero(null, null, null, null).toString())
      .isEqualTo("Hero{id=1, name='null', otherName='null', level=5, picture='null', powers='null'}");
  }
}
