package io.quarkus.sample.superheroes.hero.repository;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Test;

import io.quarkus.test.TestReactiveTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.vertx.UniAsserter;

import io.quarkus.sample.superheroes.hero.Hero;

@QuarkusTest
@TestReactiveTransaction
class HeroRepositoryTopTests {
	@Inject
	HeroRepository heroRepository;

	private static Hero hero(String name, int level) {
		var h = new Hero();
		h.setName(name);
		h.setOtherName(name + " other");
		h.setPicture("pic.png");
		h.setPowers("powers");
		h.setLevel(level);
		return h;
	}

	@Test
	void findTopOrdersByLevelDescendingAndLimits(UniAsserter asserter) {
		asserter.execute(this.heroRepository::deleteAll)
			.execute(() -> this.heroRepository.persist(hero("Hero three", 3)))
			.execute(() -> this.heroRepository.persist(hero("Hero ten", 10)))
			.execute(() -> this.heroRepository.persist(hero("Hero seven", 7)))
			.execute(() -> this.heroRepository.persist(hero("Hero five", 5)))
			.assertThat(
				() -> this.heroRepository.findTop(3),
				heroes -> assertThat(heroes)
					.extracting(Hero::getLevel)
					.containsExactly(10, 7, 5)
			)
			.assertThat(
				() -> this.heroRepository.findTop(10),
				heroes -> assertThat(heroes)
					.extracting(Hero::getLevel)
					.containsExactly(10, 7, 5, 3)
			);
	}

	@Test
	void findTopEmptyTable(UniAsserter asserter) {
		asserter.execute(this.heroRepository::deleteAll)
			.assertThat(
				() -> this.heroRepository.findTop(5),
				heroes -> assertThat(heroes).isEmpty()
			);
	}
}
