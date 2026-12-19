package io.quarkus.sample.superheroes.hero.repository;

import java.util.List;
import java.util.Random;

import jakarta.enterprise.context.ApplicationScoped;

import io.quarkus.hibernate.reactive.panache.PanacheRepository;
import io.quarkus.hibernate.reactive.panache.common.WithSession;

import io.quarkus.sample.superheroes.hero.Hero;

import io.smallrye.mutiny.Uni;

/**
 * Repository class for managing data operations on a {@link Hero}.
 */
@ApplicationScoped
@WithSession
public class HeroRepository implements PanacheRepository<Hero> {
	public Uni<Hero> findRandom() {
		return count()
			.map(count -> (count > 0) ? count : null)
			.onItem().ifNotNull().transform(count -> new Random().nextInt(count.intValue()))
			.onItem().ifNotNull().transformToUni(randomHero -> findAll().page(randomHero, 1).firstResult());
	}

	public Uni<Hero> findStrongest() {
		return findAll(io.quarkus.panache.common.Sort.by("level", io.quarkus.panache.common.Sort.Direction.Descending).and("id", io.quarkus.panache.common.Sort.Direction.Ascending)).firstResult();
	}

	public Uni<Hero> findWeakest() {
		return findAll(io.quarkus.panache.common.Sort.by("level", io.quarkus.panache.common.Sort.Direction.Ascending).and("id", io.quarkus.panache.common.Sort.Direction.Ascending)).firstResult();
	}

	public Uni<List<Hero>> findTop(int limit) {
		return findAll(io.quarkus.panache.common.Sort.by("level", io.quarkus.panache.common.Sort.Direction.Descending).and("id", io.quarkus.panache.common.Sort.Direction.Ascending)).page(0, limit).list();
	}

  private static final String NAME_LIKE_QUERY = "LOWER(name) LIKE CONCAT('%', ?1, '%') ESCAPE '\\'";

  private static String escapeLike(String name) {
    return name.toLowerCase()
      .replace("\\", "\\\\")
      .replace("%", "\\%")
      .replace("_", "\\_");
  }

  public Uni<List<Hero>> listAllWhereNameLike(String name) {
    return (name != null) ?
           list(NAME_LIKE_QUERY, escapeLike(name)) :
           Uni.createFrom().item(List::of);
  }

  public Uni<Long> countWhereNameLike(String name, Integer minLevel) {
    return (minLevel != null) ?
           count(NAME_LIKE_QUERY + " AND level >= ?2", escapeLike(name), minLevel) :
           count(NAME_LIKE_QUERY, escapeLike(name));
  }

  public Uni<Long> countByFilters(String name, Integer minLevel, Integer maxLevel) {
    var query = new StringBuilder();
    var params = new java.util.ArrayList<Object>();
    if (name != null) {
      query.append(NAME_LIKE_QUERY);
      params.add(escapeLike(name));
    }
    if (minLevel != null) {
      params.add(minLevel);
      query.append(query.isEmpty() ? "" : " AND ").append("level >= ?").append(params.size());
    }
    if (maxLevel != null) {
      params.add(maxLevel);
      query.append(query.isEmpty() ? "" : " AND ").append("level <= ?").append(params.size());
    }
    return count(query.toString(), params.toArray());
  }

  public Uni<List<Hero>> listByLevelRange(int minLevel, int maxLevel) {
    return list("level >= ?1 AND level <= ?2", io.quarkus.panache.common.Sort.by("level").and("id"), minLevel, maxLevel);
  }

  public Uni<List<Hero>> listAllPaged(int page, int size) {
    return findAll(io.quarkus.panache.common.Sort.by("id")).page(page, size).list();
  }

  public Uni<List<Hero>> listAllWhereNameLikePaged(String name, int page, int size) {
    return (name != null) ?
           find(NAME_LIKE_QUERY, io.quarkus.panache.common.Sort.by("id"), escapeLike(name)).page(page, size).list() :
           Uni.createFrom().item(List::of);
  }
}
