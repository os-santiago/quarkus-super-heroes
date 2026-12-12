package io.quarkus.sample.superheroes.villain.service;

/**
 * Utility to neutralize user-provided values before they are written to a log entry (CWE-117).
 */
final class LogSanitizer {
  private LogSanitizer() {
  }

  /**
   * Replaces carriage-return and line-feed characters with underscores.
   * @param value the user-provided value, may be {@code null}
   * @return the sanitized value, or {@code null} if the input was {@code null}
   */
  static String sanitize(String value) {
    return (value == null) ? null : value.replaceAll("[\\r\\n]", "_");
  }
}
