package io.quarkus.sample.superheroes.villain.rest;

import java.util.List;
import java.util.Optional;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response.Status;

import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;

import io.quarkus.sample.superheroes.villain.Villain;
import io.quarkus.sample.superheroes.villain.service.VillainService;

import io.smallrye.common.annotation.RunOnVirtualThread;

@Path("/")
public class UIResource {
  @Inject
  VillainService service;

  @CheckedTemplate
  static class Templates {
    static native TemplateInstance index(List<Villain> villains, long villainCount);
  }

  @GET
  @Produces(MediaType.TEXT_HTML)
  @RunOnVirtualThread
  public TemplateInstance get(@QueryParam("name_filter") Optional<String> nameFilter) {
    // Validate filter length
    if (nameFilter.isPresent() && nameFilter.get().length() > 256) {
      throw new WebApplicationException("name_filter exceeds maximum length of 256 characters", Status.BAD_REQUEST);
    }

    // Normalize blank/whitespace filter to empty (no filter)
    Optional<String> normalizedFilter = nameFilter
      .filter(f -> !f.isBlank());

    var villains = normalizedFilter
      .map(this.service::findAllVillainsHavingName)
      .orElseGet(this.service::findAllVillains);

    return Templates.index(villains, this.service.countAllVillains());
  }
}
