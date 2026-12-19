package io.quarkus.sample.superheroes.hero.rest;

import java.util.List;

import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.core.UriInfo;

import io.quarkus.hibernate.validator.runtime.jaxrs.ResteasyReactiveViolationException;
import io.quarkus.logging.Log;

import io.quarkus.sample.superheroes.hero.api.model.Hero;
import io.quarkus.sample.superheroes.hero.api.model.HeroCount;
import io.quarkus.sample.superheroes.hero.api.model.HeroPatch;
import io.quarkus.sample.superheroes.hero.api.model.HeroStats;
import io.quarkus.sample.superheroes.hero.api.resources.HeroesResource;
import io.quarkus.sample.superheroes.hero.mapping.HeroMapper;
import io.quarkus.sample.superheroes.hero.service.HeroService;

import io.smallrye.mutiny.Uni;

public class HeroResource implements HeroesResource {
	private final HeroService heroService;
	private final HeroMapper heroMapper;

	@Context
	UriInfo uriInfo;

	public HeroResource(HeroService heroService, HeroMapper heroMapper) {
		this.heroService = heroService;
		this.heroMapper = heroMapper;
	}

	@Override
	public Uni<Response> getRandomHero() {
		return this.heroService.findRandomHero()
			.onItem().ifNotNull().transform(h -> {
				Log.debugf("Found random hero: %s", h);
				return Response.ok(this.heroMapper.toApiModel(h)).build();
			})
			.replaceIfNullWith(() -> {
				Log.debug("No random hero found");
				return Response.status(Status.NOT_FOUND).build();
			});
	}

	@Override
	public Uni<Response> getStrongestHero() {
		return this.heroService.findStrongestHero()
			.onItem().ifNotNull().transform(h -> {
				Log.debugf("Found strongest hero: %s", h);
				return Response.ok(this.heroMapper.toApiModel(h)).build();
			})
			.replaceIfNullWith(() -> Response.status(Status.NOT_FOUND).build());
	}

	@Override
	public Uni<Response> getWeakestHero() {
		return this.heroService.findWeakestHero()
			.onItem().ifNotNull().transform(h -> {
				Log.debugf("Found weakest hero: %s", h);
				return Response.ok(this.heroMapper.toApiModel(h)).build();
			})
			.replaceIfNullWith(() -> Response.status(Status.NOT_FOUND).build());
	}

	@Override
	public Uni<List<Hero>> getTopHeroes(Integer limit) {
		int effectiveLimit = (limit != null) ? limit : 5;
		if (effectiveLimit < 1) {
			throw new WebApplicationException("limit must be at least 1", Status.BAD_REQUEST);
		}
		if (effectiveLimit > 50) {
			throw new WebApplicationException("limit must not be above 50", Status.BAD_REQUEST);
		}
		return this.heroService.findTopHeroes(effectiveLimit)
			.replaceIfNullWith(List::of)
			.map(this.heroMapper::toApiModelList);
	}

	@Override
	public Uni<List<Hero>> getAllHeroes(String nameFilter, Integer page, Integer size) {
		if ((nameFilter != null) && (nameFilter.length() > 256)) {
			throw new WebApplicationException("name_filter exceeds maximum length of 256 characters", Status.BAD_REQUEST);
		}
		if ((page != null) && (page < 0)) {
			throw new WebApplicationException("page must not be negative", Status.BAD_REQUEST);
		}
		if ((size != null) && ((size < 1) || (size > 100))) {
			throw new WebApplicationException("size must be between 1 and 100", Status.BAD_REQUEST);
		}
		int pageIndex = (page != null) ? page : 0;
		var heroes = (size != null)
			? ((nameFilter != null)
				? this.heroService.findAllHeroesHavingName(nameFilter, pageIndex, size)
				: this.heroService.findAllHeroes(pageIndex, size)).replaceIfNullWith(List::of)
			: ((nameFilter != null)
				? this.heroService.findAllHeroesHavingName(nameFilter)
				: this.heroService.findAllHeroes().replaceIfNullWith(List::of));

		return heroes
			.invoke(h -> Log.debugf("Total number of heroes: %d", h.size()))
			.map(this.heroMapper::toApiModelList);
	}

	@Override
	public Uni<HeroCount> getHeroesCount(String nameFilter, Integer minLevel, Integer maxLevel) {
		if ((nameFilter != null) && (nameFilter.length() > 256)) {
			throw new WebApplicationException("name_filter exceeds maximum length of 256 characters", Status.BAD_REQUEST);
		}
		if ((minLevel != null) && (minLevel < 0)) {
			throw new WebApplicationException("min_level must not be negative", Status.BAD_REQUEST);
		}
		if ((maxLevel != null) && (maxLevel < 0)) {
			throw new WebApplicationException("max_level must not be negative", Status.BAD_REQUEST);
		}
		if ((maxLevel != null) && (minLevel != null) && (maxLevel < minLevel)) {
			throw new WebApplicationException("max_level must not be lower than min_level", Status.BAD_REQUEST);
		}
		var counted = (maxLevel != null)
			? this.heroService.countHeroesByFilters(((nameFilter != null) && !nameFilter.isBlank()) ? nameFilter : null, minLevel, maxLevel)
			: (((nameFilter != null) && !nameFilter.isBlank()) ? this.heroService.countHeroesHavingName(nameFilter, minLevel) : ((minLevel != null) ? this.heroService.countHeroesWithMinLevel(minLevel) : this.heroService.countHeroes()));
		return counted
			.map(count -> {
				Log.debugf("Total heroes count: %d", count);
				return new HeroCount().count(count);
			});
	}

	@Override
	public Uni<List<Hero>> getHeroesInLevelRange(Integer minLevel, Integer maxLevel) {
		if ((minLevel == null) || (maxLevel == null)) {
			throw new WebApplicationException("min_level and max_level are required", Status.BAD_REQUEST);
		}
		if ((minLevel < 0) || (maxLevel < 0) || (maxLevel < minLevel)) {
			throw new WebApplicationException("invalid level range", Status.BAD_REQUEST);
		}
		return this.heroService.findHeroesInLevelRange(minLevel, maxLevel)
			.replaceIfNullWith(List::of)
			.map(this.heroMapper::toApiModelList);
	}

	@Override
	public Uni<HeroStats> getHeroesStats() {
		return this.heroService.findAllHeroes()
			.replaceIfNullWith(List::of)
			.map(heroes -> {
				var levels = heroes.stream().mapToInt(h -> (h.getLevel() != null) ? h.getLevel() : 0).summaryStatistics();
				var empty = levels.getCount() == 0;
				return new HeroStats().count(levels.getCount()).minLevel(empty ? 0 : levels.getMin()).maxLevel(empty ? 0 : levels.getMax()).averageLevel(empty ? 0.0 : levels.getAverage());
			});
	}

	@Override
	public Uni<Response> getHero(Long id) {
		return this.heroService.findHeroById(id)
			.onItem().ifNotNull().transform(h -> {
				Log.debugf("Found hero: %s", h);
				return Response.ok(this.heroMapper.toApiModel(h)).build();
			})
			.replaceIfNullWith(() -> {
				Log.debugf("No hero found with id %d", id);
				return Response.status(Status.NOT_FOUND).build();
			});
	}

	@Override
	public Uni<Response> createHero(Hero hero) {
		return this.heroService.persistHero(this.heroMapper.toEntity(hero))
			.map(h -> {
				var uri = this.uriInfo.getAbsolutePathBuilder().path(Long.toString(h.getId())).build();
				Log.debugf("New Hero created with URI %s", uri.toString());
				return Response.created(uri).build();
			});
	}

	@Override
	public Uni<Response> fullyUpdateHero(Long id, Hero hero) {
		var entity = this.heroMapper.toEntity(hero);

		if (entity.getId() == null) {
			entity.setId(id);
		}

		return this.heroService.replaceHero(entity)
			.onItem().ifNotNull().transform(h -> {
				Log.debugf("Hero replaced with new values %s", h);
				return Response.noContent().build();
			})
			.replaceIfNullWith(() -> {
				Log.debugf("No hero found with id %d", entity.getId());
				return Response.status(Status.NOT_FOUND).build();
			});
	}

	@Override
	public Uni<Response> replaceAllHeroes(List<Hero> heroes) {
		return this.heroService.replaceAllHeroes(this.heroMapper.toEntityList(heroes))
			.map(h -> {
				var uri = this.uriInfo.getAbsolutePathBuilder().build();
				Log.debugf("New Heroes created with URI %s", uri.toString());
				return Response.created(uri).build();
			});
	}

	@Override
	public Uni<Response> partiallyUpdateHero(Long id, HeroPatch hero) {
		var entity = this.heroMapper.toEntity(hero);

		if (entity.getId() == null) {
			entity.setId(id);
		}

		return this.heroService.partialUpdateHero(entity)
			.onItem().ifNotNull().transform(h -> {
				Log.debugf("Hero updated with new values %s", h);
				return Response.ok(this.heroMapper.toApiModel(h)).build();
			})
			.replaceIfNullWith(() -> {
				Log.debugf("No hero found with id %d", entity.getId());
				return Response.status(Status.NOT_FOUND).build();
			})
			.onFailure(ConstraintViolationException.class)
			.transform(cve -> new ResteasyReactiveViolationException(((ConstraintViolationException) cve).getConstraintViolations()));
	}

	@Override
	public Uni<Response> deleteAllHeroes() {
		return this.heroService.deleteAllHeroes()
			.invoke(() -> Log.debug("Deleted all heroes"))
			.replaceWith(Response.noContent().build());
	}

	@Override
	public Uni<Response> deleteHero(Long id) {
		return this.heroService.deleteHero(id)
			.invoke(() -> Log.debugf("Hero deleted with %d", id))
			.replaceWith(Response.noContent().build());
	}
}
