package io.quarkus.sample.superheroes.villain.rest;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response.Status;

import io.quarkus.sample.superheroes.villain.api.model.Villain;

/**
 * Validates villain picture URLs (CWE-79): only absolute http/https URLs up to 2048 characters are accepted. Null is allowed.
 */
final class VillainPictureValidator {
  static final int MAX_LENGTH = 2048;

  private VillainPictureValidator() {
  }

  static void validate(String picture) {
    if (picture == null) {
      return;
    }

    if (picture.length() > MAX_LENGTH) {
      throw new WebApplicationException("picture exceeds maximum length of " + MAX_LENGTH + " characters", Status.BAD_REQUEST);
    }

    try {
      var uri = new URI(picture);
      var scheme = uri.getScheme();
      boolean httpScheme = "http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme);
      if (!uri.isAbsolute() || !httpScheme || uri.getHost() == null || uri.getHost().isBlank()) {
        throw new WebApplicationException("picture must be an absolute http or https URL", Status.BAD_REQUEST);
      }
    }
    catch (URISyntaxException e) {
      throw new WebApplicationException("picture must be an absolute http or https URL", Status.BAD_REQUEST);
    }
  }

  static void validateAll(List<Villain> villains) {
    if (villains != null) {
      villains.forEach(v -> {
        if (v != null) {
          validate(v.getPicture());
        }
      });
    }
  }
}
