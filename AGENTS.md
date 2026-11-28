# AGENTS.md

See [CLAUDE.md](CLAUDE.md) for build commands and architecture.

## Automated changes (AI-SDLC)

Changes proposed by the AI-SDLC flow are verified in an offline sandbox:

- **What runs:** only `rest-villains` and `rest-heroes` are built and tested. Each module runs `mvn -o -f <module>/pom.xml test '-Dtest=!UIResourceTests,!*IT'` against a pre-filled dependency cache, so a new dependency cannot be resolved. Postgres is available on `localhost:5432` (villains) and `localhost:5433` (heroes); Dev Services are disabled.
- **No browser:** there is no browser and no network. Playwright tests (`UIResourceTests` and any `@WithPlaywright` test) cannot run.
- **Regression tests for templates and front-end code:** write a `@QuarkusTest` with RestAssured that requests the page and asserts on the HTML or JavaScript the server returns. For example, assert that the served page encodes a user-controlled value with `encodeURIComponent(...)` and no longer concatenates it raw. The test must fail before the fix and pass after it.
- **Naming:** the AI-SDLC verification command, not the POMs, passes `-Dtest=!UIResourceTests,!*IT`. A plain `mvn test` still runs `UIResourceTests`. A test class named `UIResourceTests` or ending in `IT` therefore never runs in verification, so use another name for new regression tests.
- **Off-limits files:** do not change `pom.xml`, `.mvn/**`, `mvnw*`, `src/main/resources/application*`, `import.sql` or `src/test/resources/**`. A change to any of these is refused.
