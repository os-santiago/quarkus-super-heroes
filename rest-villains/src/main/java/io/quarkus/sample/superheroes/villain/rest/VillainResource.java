package io.quarkus.sample.superheroes.villain.rest;

import java.util.List;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.core.UriInfo;

import io.quarkus.logging.Log;

import io.quarkus.sample.superheroes.villain.api.model.Villain;
import io.quarkus.sample.superheroes.villain.api.model.VillainCount;
import io.quarkus.sample.superheroes.villain.api.model.VillainPatch;
import io.quarkus.sample.superheroes.villain.api.model.VillainStats;
import io.quarkus.sample.superheroes.villain.api.resources.VillainsResource;
import io.quarkus.sample.superheroes.villain.mapping.VillainMapper;
import io.quarkus.sample.superheroes.villain.service.VillainService;

import io.smallrye.common.annotation.RunOnVirtualThread;

public class VillainResource implements VillainsResource {
  @Inject
	VillainService service;

  @Inject
  VillainMapper villainMapper;

  @Context
  UriInfo uriInfo;

  @Override
  @RunOnVirtualThread
  public List<Villain> getVillainsInLevelRange(Integer minLevel, Integer maxLevel) {
    if (minLevel == null) {
      throw new WebApplicationException("min_level is required", Status.BAD_REQUEST);
    }
    if (maxLevel == null) {
      throw new WebApplicationException("max_level is required", Status.BAD_REQUEST);
    }
    if (minLevel < 0 || maxLevel < 0) {
      throw new WebApplicationException("min_level and max_level must not be negative", Status.BAD_REQUEST);
    }
    if (maxLevel < minLevel) {
      throw new WebApplicationException("max_level must not be lower than min_level", Status.BAD_REQUEST);
    }
    return this.villainMapper.toApiModelList(this.service.findVillainsInLevelRange(minLevel, maxLevel));
  }

  @Override
  @RunOnVirtualThread
  public List<Villain> getVillainsByLevel(Integer level) {
    if (level == null || level < 1) {
      throw new WebApplicationException("level must be 1 or greater", Status.BAD_REQUEST);
    }
    return this.villainMapper.toApiModelList(this.service.findVillainsByLevel(level));
  }

  @Override
  @RunOnVirtualThread
  public List<Villain> searchVillainsByName(String name) {
    if (name == null || name.isBlank()) {
      throw new WebApplicationException("name must not be blank", Status.BAD_REQUEST);
    }
    if (name.length() > 256) {
      throw new WebApplicationException("name exceeds maximum length of 256 characters", Status.BAD_REQUEST);
    }
    var found = this.service.findAllVillainsHavingName(name).stream()
      .sorted(java.util.Comparator.comparing((io.quarkus.sample.superheroes.villain.Villain v) -> v.name).thenComparing(v -> v.id))
      .toList();
    return this.villainMapper.toApiModelList(found);
  }

  @Override
  @RunOnVirtualThread
  public List<Villain> getVillainsByPower(String power) {
    if (power == null || power.isBlank()) {
      throw new WebApplicationException("power must not be blank", Status.BAD_REQUEST);
    }
    if (power.length() > 256) {
      throw new WebApplicationException("power must be at most 256 characters", Status.BAD_REQUEST);
    }
    return this.villainMapper.toApiModelList(this.service.findVillainsByPower(power));
  }

  @Override
  @RunOnVirtualThread
	public Response getRandomVillain() {
		return this.service.findRandomVillain()
			.map(v -> {
				Log.debugf("Found random villain: %s", v);
				return Response.ok(this.villainMapper.toApiModel(v)).build();
			})
			.orElseGet(() -> {
				Log.debug("No random villain found");
				return Response.status(Status.NOT_FOUND).build();
			});
	}

  @Override
  @RunOnVirtualThread
	public Response getStrongestVillain() {
		return this.service.findStrongestVillain()
			.map(v -> {
				Log.debugf("Found strongest villain: %s", v);
				return Response.ok(this.villainMapper.toApiModel(v)).build();
			})
			.orElseGet(() -> {
				Log.debug("No strongest villain found");
				return Response.status(Status.NOT_FOUND).build();
			});
	}

  @Override
  @RunOnVirtualThread
	public Response getWeakestVillain() {
		return this.service.findWeakestVillain()
			.map(v -> {
				Log.debugf("Found weakest villain: %s", v);
				return Response.ok(this.villainMapper.toApiModel(v)).build();
			})
			.orElseGet(() -> {
				Log.debug("No weakest villain found");
				return Response.status(Status.NOT_FOUND).build();
			});
	}

  @Override
  @RunOnVirtualThread
	public List<Villain> getTopVillains(Integer limit) {
    int effectiveLimit = (limit == null) ? 5 : limit;
    if (effectiveLimit < 1 || effectiveLimit > 50) {
      throw new WebApplicationException("limit must be between 1 and 50", Status.BAD_REQUEST);
    }
    return this.villainMapper.toApiModelList(this.service.findTopVillains(effectiveLimit));
	}

  @Override
  @RunOnVirtualThread
  public io.quarkus.sample.superheroes.villain.api.model.NaughtyList getNaughtyList(Integer limit) {
    int effectiveLimit = (limit == null) ? 5 : limit;
    if (effectiveLimit < 1 || effectiveLimit > 25) {
      throw new WebApplicationException("limit must be between 1 and 25", Status.BAD_REQUEST);
    }
    var entries = new java.util.ArrayList<io.quarkus.sample.superheroes.villain.api.model.NaughtyListEntry>();
    int rank = 1;
    for (var v : this.service.findNaughtyList(effectiveLimit)) {
      var entry = new io.quarkus.sample.superheroes.villain.api.model.NaughtyListEntry();
      entry.setRank(rank++);
      entry.setName(v.name);
      entry.setOtherName(v.otherName);
      entry.setLevel(v.level);
      entries.add(entry);
    }
    var result = new io.quarkus.sample.superheroes.villain.api.model.NaughtyList();
    result.setTitle("Naughty list");
    result.setEntries(entries);
    return result;
  }

  @Override
  @RunOnVirtualThread
	public List<Villain> getAllVillains(String nameFilter, Integer page, Integer size) {
    if (page != null && page < 0) {
      throw new WebApplicationException("page must not be negative", Status.BAD_REQUEST);
    }
    if (size != null && (size < 1 || size > 100)) {
      throw new WebApplicationException("size must be between 1 and 100", Status.BAD_REQUEST);
    }
    if (size != null) {
      if (nameFilter != null && nameFilter.length() > 256) {
        throw new WebApplicationException("name_filter exceeds maximum length of 256 characters", Status.BAD_REQUEST);
      }
      String pageFilter = (nameFilter == null || nameFilter.isBlank()) ? null : nameFilter;
      return this.villainMapper.toApiModelList(this.service.findVillainsPage(pageFilter, page == null ? 0 : page, size));
    }

    // Validate filter length
    if (nameFilter != null && nameFilter.length() > 256) {
      throw new WebApplicationException("name_filter exceeds maximum length of 256 characters", Status.BAD_REQUEST);
    }

    // Normalize blank/whitespace filter to null (no filter)
    String normalizedFilter = nameFilter;
    if (normalizedFilter != null && normalizedFilter.isBlank()) {
      normalizedFilter = null;
    }

    var villains = (normalizedFilter != null)
      ? this.service.findAllVillainsHavingName(normalizedFilter)
      : this.service.findAllVillains();

		Log.debugf("Total number of villains: %d", villains.size());

		return this.villainMapper.toApiModelList(villains);
	}

  @Override
  @RunOnVirtualThread
	public VillainCount getVillainsCount(String nameFilter, Integer minLevel, Integer maxLevel) {
    // Validate filter length
    if (nameFilter != null && nameFilter.length() > 256) {
      throw new WebApplicationException("name_filter exceeds maximum length of 256 characters", Status.BAD_REQUEST);
    }

    // Normalize blank/whitespace filter to null (no filter)
    String normalizedFilter = nameFilter;
    if (normalizedFilter != null && normalizedFilter.isBlank()) {
      normalizedFilter = null;
    }

    if (minLevel != null && minLevel < 0) {
      throw new WebApplicationException("min_level must not be negative", Status.BAD_REQUEST);
    }
    if (maxLevel != null && maxLevel < 0) {
      throw new WebApplicationException("max_level must not be negative", Status.BAD_REQUEST);
    }
    if (maxLevel != null && minLevel != null && maxLevel < minLevel) {
      throw new WebApplicationException("max_level must not be lower than min_level", Status.BAD_REQUEST);
    }

    long count = (maxLevel != null)
      ? this.service.countVillainsInLevelRange(normalizedFilter, minLevel, maxLevel)
      : (minLevel != null)
      ? this.service.countVillainsWithMinLevel(normalizedFilter, minLevel)
      : (normalizedFilter != null)
        ? this.service.countAllVillainsHavingName(normalizedFilter)
        : this.service.countAllVillains();
    Log.debugf("Count of villains: %d", count);
    VillainCount villainCount = new VillainCount();
		villainCount.setCount(count);
		return villainCount;
	}

  @Override
  @RunOnVirtualThread
  public VillainStats getVillainsStats() {
    var stats = new VillainStats();
    long count = this.service.countAllVillains();
    stats.setCount(count);

    if (count == 0) {
      stats.setMinLevel(0);
      stats.setMaxLevel(0);
      stats.setAverageLevel(0.0);
    }
    else {
      stats.setMinLevel(this.service.findWeakestVillain().map(v -> v.level).orElse(0));
      stats.setMaxLevel(this.service.findStrongestVillain().map(v -> v.level).orElse(0));
      stats.setAverageLevel(this.service.averageVillainLevel());
    }

    Log.debugf("Villains stats: %s", stats);
    return stats;
  }

  @Override
  @RunOnVirtualThread
  public List<String> getVillainNames() {
    return this.service.findVillainNames();
  }

  @Override
  @RunOnVirtualThread
  public List<io.quarkus.sample.superheroes.villain.api.model.VillainLevelCount> getVillainLevelCounts() {
    return this.service.countVillainsByLevel().stream()
      .map(row -> {
        var item = new io.quarkus.sample.superheroes.villain.api.model.VillainLevelCount();
        item.setLevel(((Number) row[0]).intValue());
        item.setCount(((Number) row[1]).longValue());
        return item;
      })
      .toList();
  }

  @Override
  @RunOnVirtualThread
	public Response getVillain(Long id) {
		return this.service.findVillainById(id)
			.map(v -> {
				Log.debugf("Found villain: %s", v);
				return Response.ok(this.villainMapper.toApiModel(v)).build();
			})
			.orElseGet(() -> {
				Log.debugf("No villain found with id %d", id);
				return Response.status(Status.NOT_FOUND).build();
			});
	}

  @Override
  @RunOnVirtualThread
	public Response createVillain(Villain villain) {
		var v = this.service.persistVillain(this.villainMapper.toEntity(villain));
		var uri = this.uriInfo.getAbsolutePathBuilder().path(Long.toString(v.id)).build();
		Log.debugf("New villain created with URI %s", uri.toString());
		return Response.created(uri).build();
	}

  @Override
  @RunOnVirtualThread
	public Response fullyUpdateVillain(Long id, Villain villain) {
    var entity = this.villainMapper.toEntity(villain);

    if (entity.id == null) {
			entity.id = id;
		}

		return this.service.replaceVillain(entity)
			.map(v -> {
				Log.debugf("Villain replaced with new values %s", v);
				return Response.noContent().build();
			})
			.orElseGet(() -> {
				Log.debugf("No villain found with id %d", entity.id);
				return Response.status(Status.NOT_FOUND).build();
			});
	}

  @Override
  @RunOnVirtualThread
  public Response replaceAllVillains(List<Villain> villains) {
    this.service.replaceAllVillains(this.villainMapper.toEntityList(villains));
		var uri = this.uriInfo.getAbsolutePathBuilder().build();
		Log.debugf("New Villains created with URI %s", uri.toString());
		return Response.created(uri).build();
  }

  @Override
  @RunOnVirtualThread
	public Response partiallyUpdateVillain(Long id, VillainPatch villain) {
    var entity = this.villainMapper.toEntity(villain);

		if (entity.id == null) {
			entity.id = id;
		}

		return this.service.partialUpdateVillain(entity)
			.map(v -> {
				Log.debugf("Villain updated with new values %s", v);
				return Response.ok(this.villainMapper.toApiModel(v)).build();
			})
			.orElseGet(() -> {
				Log.debugf("No villain found with id %d", entity.id);
				return Response.status(Status.NOT_FOUND).build();
			});
	}

  @Override
  @RunOnVirtualThread
	public Response deleteAllVillains() {
		this.service.deleteAllVillains();
		Log.debug("Deleted all villains");
		return Response.noContent().build();
	}

  @Override
  @RunOnVirtualThread
	public Response deleteVillain(Long id) {
		this.service.deleteVillain(id);
		Log.debugf("Villain with id %d deleted ", id);
		return Response.noContent().build();
	}

}
