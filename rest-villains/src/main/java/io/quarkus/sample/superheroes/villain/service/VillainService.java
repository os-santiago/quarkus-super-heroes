package io.quarkus.sample.superheroes.villain.service;

import static jakarta.transaction.Transactional.TxType.*;

import java.util.List;
import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import jakarta.validation.constraints.NotNull;

import io.quarkus.logging.Log;

import io.quarkus.sample.superheroes.villain.Villain;
import io.quarkus.sample.superheroes.villain.config.VillainConfig;
import io.quarkus.sample.superheroes.villain.mapping.VillainFullUpdateMapper;
import io.quarkus.sample.superheroes.villain.mapping.VillainPartialUpdateMapper;

import io.opentelemetry.instrumentation.annotations.SpanAttribute;
import io.opentelemetry.instrumentation.annotations.WithSpan;

/**
 * Service class containing business methods for the application.
 */
@ApplicationScoped
@Transactional(REQUIRED)
public class VillainService {
  @Inject
	Validator validator;

  @Inject
  VillainConfig villainConfig;

  @Inject
  VillainPartialUpdateMapper villainPartialUpdateMapper;

  @Inject
  VillainFullUpdateMapper villainFullUpdateMapper;

	@Transactional(SUPPORTS)
  @WithSpan("VillainService.findAllVillains")
	public List<Villain> findAllVillains() {
    Log.debug("Getting all villains");
    return Optional.ofNullable(Villain.<Villain>listAll())
      .orElseGet(List::of);
	}

  @Transactional(SUPPORTS)
  @WithSpan("VillainService.findVillainNames")
  public List<String> findVillainNames() {
    Log.debug("Getting all villain names");
    return Optional.ofNullable(Villain.<Villain>listAll())
      .orElseGet(List::of)
      .stream()
      .sorted(java.util.Comparator.comparing((Villain v) -> v.name, String.CASE_INSENSITIVE_ORDER).thenComparing(v -> v.id))
      .map(v -> v.name)
      .toList();
  }

  @Transactional(SUPPORTS)
  @WithSpan("VillainService.findAllVillainsHavingName")
  public List<Villain> findAllVillainsHavingName(@SpanAttribute("arg.name") String name) {
    Log.debugf("Finding all villains having name = %s", LogSanitizer.sanitize(name));
    return Optional.ofNullable(Villain.listAllWhereNameLike(name))
      .orElseGet(List::of);
  }

  @Transactional(SUPPORTS)
  @WithSpan("VillainService.findVillainsByPower")
  public List<Villain> findVillainsByPower(@SpanAttribute("arg.power") String power) {
    Log.debugf("Finding villains having power = %s", LogSanitizer.sanitize(power));
    return Optional.ofNullable(Villain.listByPower(power)).orElseGet(List::of);
  }

  @Transactional(SUPPORTS)
  @WithSpan("VillainService.findVillainsPage")
  public List<Villain> findVillainsPage(String name, int page, int size) {
    Log.debugf("Finding villains page = %d, size = %d", page, size);
    return Optional.ofNullable(Villain.listPage(name, page, size))
      .orElseGet(List::of);
  }

  @Transactional(SUPPORTS)
  @WithSpan("VillainService.findVillainById")
  public Optional<Villain> findVillainById(@SpanAttribute("arg.id") Long id) {
    Log.debugf("Finding villain by id = %d", id);
    return Villain.findByIdOptional(id);
  }

  @Transactional(SUPPORTS)
  @WithSpan("VillainService.findVillainsByLevel")
  public List<Villain> findVillainsByLevel(@SpanAttribute("arg.level") int level) {
    Log.debugf("Finding villains by level = %d", level);
    return Optional.ofNullable(Villain.listByLevel(level)).orElseGet(List::of);
  }

  @Transactional(SUPPORTS)
  @WithSpan("VillainService.findVillainsInLevelRange")
  public List<Villain> findVillainsInLevelRange(@SpanAttribute("arg.minLevel") int minLevel, @SpanAttribute("arg.maxLevel") int maxLevel) {
    Log.debugf("Finding villains with level between %d and %d", minLevel, maxLevel);
    return Optional.ofNullable(Villain.<Villain>list("level >= ?1 and level <= ?2", io.quarkus.panache.common.Sort.by("level").and("id"), minLevel, maxLevel))
      .orElseGet(List::of);
  }

  @Transactional(SUPPORTS)
  @WithSpan("VillainService.countVillainsByLevel")
  public List<Object[]> countVillainsByLevel() {
    return Villain.countByLevel();
  }

	@Transactional(SUPPORTS)
  @WithSpan("VillainService.findRandomVillain")
	public Optional<Villain> findRandomVillain() {
    Log.debug("Finding a random villain");
		return Villain.findRandom();
	}

	@Transactional(SUPPORTS)
  @WithSpan("VillainService.findStrongestVillain")
	public Optional<Villain> findStrongestVillain() {
    Log.debug("Finding the strongest villain");
		return Villain.findStrongest();
	}

	@Transactional(SUPPORTS)
  @WithSpan("VillainService.findWeakestVillain")
	public Optional<Villain> findWeakestVillain() {
    Log.debug("Finding the weakest villain");
		return Villain.findWeakest();
	}

	@Transactional(SUPPORTS)
  @WithSpan("VillainService.findTopVillains")
	public List<Villain> findTopVillains(int limit) {
    Log.debugf("Finding the top %d villains", limit);
		return Optional.ofNullable(Villain.findTop(limit)).orElseGet(List::of);
	}

	@Transactional(SUPPORTS)
	@WithSpan("VillainService.findNaughtyList")
	public List<Villain> findNaughtyList(int limit) {
		return Villain.findNaughtyList(limit);
	}

	@Transactional(SUPPORTS)
  @WithSpan("VillainService.countAllVillains")
	public long countAllVillains() {
    Log.debug("Counting all villains");
		return Villain.count();
	}

	@Transactional(SUPPORTS)
	@WithSpan("VillainService.averageVillainLevel")
	public double averageVillainLevel() {
		Log.debug("Computing average villain level");
		return Villain.<Villain>listAll().stream()
			.filter(v -> v.level != null)
			.mapToInt(v -> v.level)
			.average()
			.orElse(0);
	}

	@Transactional(SUPPORTS)
  @WithSpan("VillainService.countAllVillainsHavingName")
	public long countAllVillainsHavingName(@SpanAttribute("arg.name") String name) {
    Log.debugf("Counting all villains having name = %s", LogSanitizer.sanitize(name));
		return Villain.countWhereNameLike(name);
	}

  @Transactional(SUPPORTS)
  @WithSpan("VillainService.countVillainsWithMinLevel")
  public long countVillainsWithMinLevel(String name, @SpanAttribute("arg.minLevel") int minLevel) {
    Log.debugf("Counting villains with level >= %d and name = %s", minLevel, LogSanitizer.sanitize(name));
    if (name == null) {
      return Villain.count("level >= ?1", minLevel);
    }
    return Villain.listAllWhereNameLike(name).stream().filter(v -> v.level != null && v.level >= minLevel).count();
  }

  @Transactional(SUPPORTS)
  @WithSpan("VillainService.countVillainsInLevelRange")
  public long countVillainsInLevelRange(String name, Integer minLevel, @SpanAttribute("arg.maxLevel") int maxLevel) {
    final int min = (minLevel == null) ? 0 : minLevel;
    Log.debugf("Counting villains with level between %d and %d and name = %s", min, maxLevel, LogSanitizer.sanitize(name));
    if (name == null) {
      return Villain.count("level >= ?1 and level <= ?2", min, maxLevel);
    }
    return Villain.listAllWhereNameLike(name).stream().filter(v -> v.level != null && v.level >= min && v.level <= maxLevel).count();
  }

  @WithSpan("VillainService.persistVillain")
	public Villain persistVillain(@SpanAttribute("arg.villain") @NotNull @Valid Villain villain) {
    Log.debugf("Persisting villain: %s", villain);
		villain.level = (int) Math.round(villain.level * this.villainConfig.level().multiplier());
		Villain.persist(villain);

		return villain;
	}

  @WithSpan("VillainService.replaceVillain")
	public Optional<Villain> replaceVillain(@SpanAttribute("arg.villain") @NotNull @Valid Villain villain) {
    Log.debugf("Replacing villain: %s", villain);
		return Villain.findByIdOptional(villain.id)
			.map(Villain.class::cast) // Only here for type erasure within the IDE
			.map(v -> {
				this.villainFullUpdateMapper.mapFullUpdate(villain, v);
				return v;
			});
	}

  @WithSpan("VillainService.partialUpdateVillain")
	public Optional<Villain> partialUpdateVillain(@SpanAttribute("arg.villain") @NotNull Villain villain) {
    Log.debugf("Partially updating villain: %s", villain);
		return Villain.findByIdOptional(villain.id)
			.map(Villain.class::cast) // Only here for type erasure within the IDE
			.map(v -> {
				this.villainPartialUpdateMapper.mapPartialUpdate(villain, v);
				return v;
			})
			.map(this::validatePartialUpdate);
	}

  @WithSpan("VillainService.replaceAllVillains")
  public void replaceAllVillains(@SpanAttribute("arg.villains") List<Villain> villains) {
    Log.debug("Replacing all villains");
    deleteAllVillains();
    Villain.persist(villains);
  }

	/**
	 * Validates a {@link Villain} for a partial update according to annotated validation rules on the {@link Villain} object.
	 * @param villain The {@link Villain}
	 * @return The same {@link Villain} that was passed in, assuming it passes validation. The return is used as a convenience so the method can be called in a functional pipeline.
	 * @throws ConstraintViolationException If validation fails
	 */
	private Villain validatePartialUpdate(Villain villain) {
		var violations = this.validator.validate(villain);

		if ((violations != null) && !violations.isEmpty()) {
			throw new ConstraintViolationException(violations);
		}

		return villain;
	}

  @WithSpan("VillainService.deleteAllVillains")
	public void deleteAllVillains() {
    Log.debug("Deleting all villains");
		List<Villain> villains = Villain.listAll();
		villains.stream()
			.map(v -> v.id)
			.forEach(this::deleteVillain);
	}

  @WithSpan("VillainService.deleteVillain")
	public void deleteVillain(@SpanAttribute("arg.id") Long id) {
    Log.debugf("Deleting villain by id = %d", id);
		Villain.deleteById(id);
	}
}
