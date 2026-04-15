# gitter Development Guidelines

Auto-generated from all feature plans. Last updated: 2026-04-12

## Active Technologies

- Java 21 + Picocli 4.7.6, Gson 2.11.0, JUnit 5.11+ (JUnit Jupiter) (001-gitter-core-commands)

## Project Structure

```text
src/
tests/
```

## Commands

# Add commands for Java 21

## Code Style

Java 21: Follow standard conventions

## Recent Changes

- 001-gitter-core-commands: Added Java 21 + Picocli 4.7.6, Gson 2.11.0, JUnit 5.11+ (JUnit Jupiter)

<!-- MANUAL ADDITIONS START -->

## Local documentation (required per implementation)

When you implement or change **user-visible CLI behavior** (or related tests/workflows):

1. Add or update a guide under **`docs/guides/`** (or extend **`docs/guides/local-testing-by-phase.md`** for small CLI additions).
2. Register it in **`docs/guides/README.md`** (guide index table).
3. Include: build steps, manual commands (expected output/exit), and relevant **`mvn test`** / `-Dtest=…` targets.
4. Use **`docs/guides/TEMPLATE-feature-guide.md`** as a skeleton when adding a new topic file.

<!-- MANUAL ADDITIONS END -->
