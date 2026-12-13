package io.quarkus.sample.superheroes.hero.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.Stream;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Test;

import io.quarkus.logging.Log;
import io.quarkus.test.TestReactiveTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.vertx.UniAsserter;

import io.quarkus.sample.superheroes.hero.Hero;

@QuarkusTest
@TestReactiveTransaction
class HeroRepositoryTests {
	private static final String DEFAULT_NAME = "Super Chocolatine";
	private static final String DEFAULT_OTHER_NAME = "Super Chocolatine chocolate in";
	private static final String DEFAULT_PICTURE = "super_chocolatine.png";
	private static final String DEFAULT_POWERS = "does not eat pain au chocolat";
	private static final int DEFAULT_LEVEL = 42;
	
	@Inject
	HeroRepository heroRepository;

	@Test
	void findRandomNotFound(UniAsserter asserter) {
		asserter.execute(this.heroRepository::deleteAll)
			.assertEquals(this.heroRepository::count, 0L)
			.assertThat(
				this.heroRepository::findRandom,
				hero -> assertThat(hero).isNull()
			);
	}
	
	@Test
	void findRandomFound(UniAsserter asserter) {
		Hero hero = new Hero();
		hero.setName(DEFAULT_NAME);
		hero.setOtherName(DEFAULT_OTHER_NAME);
		hero.setPicture(DEFAULT_PICTURE);
		hero.setPowers(DEFAULT_POWERS);
		hero.setLevel(DEFAULT_LEVEL);

		asserter.execute(this.heroRepository::deleteAll)
			.assertEquals(this.heroRepository::count, 0L)
			.execute(() -> this.heroRepository.persist(hero))
			.assertEquals(this.heroRepository::count, 1L)
			.assertThat(
				this.heroRepository::findRandom,
				h -> {
					assertThat(h)
						.isNotNull()
						.usingRecursiveComparison()
						.isEqualTo(hero);

					assertThat(h.getId())
						.isNotNull()
						.isPositive();
				}
			);
	}

  @Test
  void findAllWhereNameLikeFound(UniAsserter asserter) {
    // Doing it this way because UniAsserter doesn't work well with ParameterizedTest
    var names = Stream.of(DEFAULT_NAME, "choco", "Choco", "CHOCO", "Chocolatine", "super", "l", "");

    Hero hero = new Hero();
    hero.setName(DEFAULT_NAME);
    hero.setOtherName(DEFAULT_OTHER_NAME);
    hero.setPicture(DEFAULT_PICTURE);
    hero.setPowers(DEFAULT_POWERS);
    hero.setLevel(DEFAULT_LEVEL);

    asserter.execute(this.heroRepository::deleteAll)
      .assertEquals(this.heroRepository::count, 0L)
      .execute(() -> this.heroRepository.persist(hero))
      .assertEquals(this.heroRepository::count, 1L);

    names.forEach(name ->
      asserter.execute(() -> Log.infof("Inside listAllWhereNameLike(%s)", name))
        .assertThat(
          () -> this.heroRepository.listAllWhereNameLike(name),
          heroes ->
            assertThat(heroes)
              .isNotNull()
              .hasSize(1)
              .first()
              .usingRecursiveComparison()
              .isEqualTo(hero)
        )
    );
  }

  @Test
  void findAllWhereNameLikeNotFound(UniAsserter asserter) {
    // Doing it this way because UniAsserter doesn't work well with ParameterizedTest
    var names = Stream.of("v", "support", "chocolate", null);

    Hero hero = new Hero();
    hero.setName(DEFAULT_NAME);
    hero.setOtherName(DEFAULT_OTHER_NAME);
    hero.setPicture(DEFAULT_PICTURE);
    hero.setPowers(DEFAULT_POWERS);
    hero.setLevel(DEFAULT_LEVEL);

    asserter.execute(this.heroRepository::deleteAll)
      .assertEquals(this.heroRepository::count, 0L)
      .execute(() -> this.heroRepository.persist(hero))
      .assertEquals(this.heroRepository::count, 1L);

    names.forEach(name ->
      asserter.execute(() -> Log.infof("Inside findAllWhereNameLikeNotFound(%s)", name))
        .assertThat(
          () -> this.heroRepository.listAllWhereNameLike(name),
          heroes ->
            assertThat(heroes)
              .isNotNull()
              .isEmpty()
        )
    );
  }

  @Test
  void wildcardsAreMatchedLiterally(UniAsserter asserter) {
    Hero plain = new Hero();
    plain.setName(DEFAULT_NAME);
    plain.setOtherName(DEFAULT_OTHER_NAME);
    plain.setPicture(DEFAULT_PICTURE);
    plain.setPowers(DEFAULT_POWERS);
    plain.setLevel(DEFAULT_LEVEL);

    Hero special = new Hero();
    special.setName("Ab%c_d\\e");
    special.setOtherName(DEFAULT_OTHER_NAME);
    special.setPicture(DEFAULT_PICTURE);
    special.setPowers(DEFAULT_POWERS);
    special.setLevel(DEFAULT_LEVEL);

    asserter.execute(this.heroRepository::deleteAll)
      .execute(() -> this.heroRepository.persist(plain))
      .execute(() -> this.heroRepository.persist(special))
      .assertEquals(this.heroRepository::count, 2L);

    for (String f : new String[] { "%", "_", "\\", "b%c", "c_d", "d\\e" }) {
      asserter.assertThat(() -> this.heroRepository.listAllWhereNameLike(f),
        heroes -> assertThat(heroes).hasSize(1).first().extracting(Hero::getName).isEqualTo("Ab%c_d\\e"));
      asserter.assertThat(() -> this.heroRepository.listAllWhereNameLikePaged(f, 0, 10),
        heroes -> assertThat(heroes).hasSize(1).first().extracting(Hero::getName).isEqualTo("Ab%c_d\\e"));
    }

    asserter.assertThat(() -> this.heroRepository.listAllWhereNameLike("CHOCO"),
      heroes -> assertThat(heroes).hasSize(1).first().extracting(Hero::getName).isEqualTo(DEFAULT_NAME));
    asserter.assertThat(() -> this.heroRepository.listAllWhereNameLikePaged("CHOCO", 0, 10),
      heroes -> assertThat(heroes).hasSize(1).first().extracting(Hero::getName).isEqualTo(DEFAULT_NAME));
    asserter.assertThat(() -> this.heroRepository.listAllWhereNameLike("a%d"),
      heroes -> assertThat(heroes).isEmpty());
    asserter.assertThat(() -> this.heroRepository.listAllWhereNameLikePaged("b_c", 0, 10),
      heroes -> assertThat(heroes).isEmpty());
  }
}
