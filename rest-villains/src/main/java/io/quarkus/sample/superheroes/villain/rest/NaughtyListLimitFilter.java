package io.quarkus.sample.superheroes.villain.rest;

import java.io.IOException;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

/**
 * Rejects a non-numeric or out-of-range {@code limit} on the naughty-list endpoint with HTTP 400
 * (the framework would otherwise answer 404 for an unconvertible query parameter).
 */
@Provider
public class NaughtyListLimitFilter implements ContainerRequestFilter {
  @Override
  public void filter(ContainerRequestContext ctx) throws IOException {
    var path = ctx.getUriInfo().getPath();
    if (path == null || !path.endsWith("/api/villains/naughty-list")) {
      return;
    }
    var limit = ctx.getUriInfo().getQueryParameters().getFirst("limit");
    if (limit == null) {
      return;
    }
    try {
      int value = Integer.parseInt(limit.trim());
      if (value < 1 || value > 25) {
        ctx.abortWith(Response.status(Response.Status.BAD_REQUEST).entity("limit must be between 1 and 25").build());
      }
    }
    catch (NumberFormatException e) {
      ctx.abortWith(Response.status(Response.Status.BAD_REQUEST).entity("limit must be a number").build());
    }
  }
}
