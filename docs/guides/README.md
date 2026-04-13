# gitter — local guides

Hands-on documentation for building and exercising the CLI on your machine.

## Implementation policy (required)

For **every implementation** that ships or changes **user-visible CLI behavior**, **tests**, or **workflows**:

1. **Add or update** a markdown guide under `docs/guides/`.
   - Prefer a **focused** file per feature or phase (e.g. `checkout-branch.md`) when it is non-trivial.
   - For small additions, extend **[local-testing-by-phase.md](./local-testing-by-phase.md)** instead of many tiny files.
2. **Register** the guide in the **table below** (new row with purpose and link).
3. **Include** in the guide at minimum:
   - How to build the runnable artifact (`mvn package`, JAR path).
   - **Manual** steps (commands, expected stdout/stderr/exit).
   - **`mvn test`** targets (`-Dtest=…` or full suite) that cover the change.
4. Align wording and regex expectations with **`specs/001-gitter-core-commands/contracts/cli-commands.md`** when applicable.

Use **[TEMPLATE-feature-guide.md](./TEMPLATE-feature-guide.md)** as a starting point for new guides.

This policy is also recorded in **`CLAUDE.md`**, **`.specify/memory/constitution.md`**, **`.specify/templates/tasks-template.md`**, and the active feature **`tasks.md`**.

---

## Guide index

| Document | Purpose |
|----------|---------|
| [local-testing-by-phase.md](./local-testing-by-phase.md) | Build the JAR, run commands per **spec phase** (US1–US4+), map **automated ITs**, troubleshooting |
| [reset-mixed.md](./reset-mixed.md) | **Phase 6** — `reset` (mixed mode): scenarios, ref resolution, checks |
| [TEMPLATE-feature-guide.md](./TEMPLATE-feature-guide.md) | Copy for **new** feature-specific guides |

**Spec source:** `specs/001-gitter-core-commands/tasks.md`  
**Contract checks:** `specs/001-gitter-core-commands/contracts/cli-commands.md`
