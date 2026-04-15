---
description: "Task list for gitter core CLI (001-gitter-core-commands)"
---

# Tasks: gitter core CLI commands

**Input**: Design documents from `/Users/ankul.choudhary/Documents/mine-docs/leadership-prep/repos/gitter/specs/001-gitter-core-commands/`

**Prerequisites**: `plan.md`, `spec.md`, `research.md`, `data-model.md`, `contracts/cli-commands.md`, `quickstart.md`

**Tests**: Integration and unit tests included where the project constitution requires JUnit 5 and regex-friendly CLI verification (`contracts/cli-commands.md`).

**Local guides**: Each phase or user story that changes CLI behavior MUST ship with updated manual documentation under **`docs/guides/`** (new file or updates to **`local-testing-by-phase.md`**), registered in **`docs/guides/README.md`**. See **`docs/guides/TEMPLATE-feature-guide.md`**.

**Organization**: Phases follow user story priority P1→P5 from `spec.md`.

## Implementation progress (user stories)

**Authoritative detail** is in each phase below (`- [x]` = done, `- [ ]` = not done).  
**Keep this table in sync** when you mark tasks, so you can see story-level status without scrolling.

| Story | Phase | Tasks | Status (this file) |
|-------|-------|-------|--------------------|
| — | 1 Setup | T001–T003 | Done |
| — | 2 Foundational | T004–T019 | Done |
| **US1** (P1) MVP | 3 | T020–T026 | **Done** |
| **US2** (P2) Help | 4 | T027–T028 | Not done |
| **US3** (P3) Log | 5 | T029–T031 | Not done |
| **US4** (P4) Reset | 6 | T032–T033 | Not done |
| **US5** (P5) Checkout | 7 | T034–T035 | Not done |
| — | 8 Polish | T036–T040 | Done |

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no ordering dependency within the same phase)
- **[USn]**: User story label (US1…US5) — required for user story phase tasks only

## Path Conventions

- Maven module at repository root: `pom.xml`, `src/main/java/com/gitter/`, `src/test/java/com/gitter/`

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Maven project, dependencies, shade JAR, package skeleton

- [x] T001 Create `pom.xml` at repository root with `groupId` `com.gitter`, `artifactId` `gitter`, Java 21 release, dependencies Picocli 4.7.6, Gson 2.11.0, JUnit Jupiter 5.11+, `maven-surefire-plugin`, `maven-shade-plugin` with `Main-Class` `com.gitter.cli.GitterApplication`
- [x] T002 [P] Create empty package tree `src/main/java/com/gitter/cli/`, `command/`, `command/impl/`, `repo/`, `object/`, `error/` per `plan.md`
- [x] T003 [P] Create test package tree `src/test/java/com/gitter/command/`, `object/`, `integration/`, `support/`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Object store, refs, index, lock, repository API, CLI shell, test support — **no user story ships before this phase completes**

**⚠️ CRITICAL**: User story phases MUST NOT start until T004–T019 are done

- [x] T004 Implement `GitterException` in `src/main/java/com/gitter/error/GitterException.java` plus subclasses `RepositoryNotFoundException.java`, `LockException.java`, `RefNotFoundException.java`, `InvalidObjectException.java` in the same package
- [x] T005 Implement `Hashing.java` in `src/main/java/com/gitter/object/Hashing.java` (SHA-256, lowercase hex object ids)
- [x] T006 Implement `ObjectType.java` enum in `src/main/java/com/gitter/object/ObjectType.java`
- [x] T007 Implement blob encode/decode and `Blob.java` record in `src/main/java/com/gitter/object/Blob.java` per `research.md` canonical format
- [x] T008 Implement tree encode/decode and `Tree.java` record in `src/main/java/com/gitter/object/Tree.java` per `research.md` text-line grammar
- [x] T009 Implement `Person.java` record in `src/main/java/com/gitter/object/Person.java` and `Commit.java` record with commit object serialization in `src/main/java/com/gitter/object/Commit.java`
- [x] T010 Implement `ObjectStore.java` in `src/main/java/com/gitter/object/ObjectStore.java` (read/write under `.gitter/objects/` with 2+62 hex path split)
- [x] T011 Implement immutable index records and `Index.java` in `src/main/java/com/gitter/repo/Index.java` (Gson load/save to `.gitter/index`, `version` field per `data-model.md`)
- [x] T012 Implement `Refs.java` in `src/main/java/com/gitter/repo/Refs.java` for `.gitter/HEAD` and `.gitter/refs/heads/<name>`
- [x] T013 Implement `RepositoryLock.java` in `src/main/java/com/gitter/repo/RepositoryLock.java` using `java.nio.channels.FileChannel` exclusive lock on `.gitter/gitter.lock`
- [x] T014 Implement `Repository.java` in `src/main/java/com/gitter/repo/Repository.java` (discover repo root from cwd, `init` layout, open for read/write, integrate lock for mutating operations)
- [x] T015 Implement `CommandContext.java` in `src/main/java/com/gitter/command/CommandContext.java` (cwd `Path`, stdout/stderr `PrintStream`, optional `Repository`)
- [x] T016 Implement `GitterCommand.java` in `src/main/java/com/gitter/command/GitterCommand.java` (execute with context; metadata for registry)
- [x] T017 Implement `CommandRegistry.java` in `src/main/java/com/gitter/command/CommandRegistry.java` (register all command names for help and tests)
- [x] T018 Implement `GitterApplication.java` in `src/main/java/com/gitter/cli/GitterApplication.java` (Picocli `@Command`, register eight subcommands — may delegate to stubs until story phases)
- [x] T019 Implement `CliTestSupport.java` in `src/test/java/com/gitter/support/CliTestSupport.java` (invoke `CommandLine`, capture stdout/stderr, regex helpers aligned with `contracts/cli-commands.md`)

**Checkpoint**: Foundation ready — user stories can proceed in priority order

---

## Phase 3: User Story 1 — Create a repository and record snapshots (Priority: P1) 🎯 MVP

**Goal**: `init`, `add`, `status`, `commit` working end-to-end with `.gitter` layout and content-addressable storage

**Independent Test**: In a temp directory: `init` → create file → `add` → `status` shows staged → `commit -m` → `status` clean — matches `spec.md` User Story 1

### Implementation for User Story 1

- [x] T020 [US1] Implement `InitCommand.java` in `src/main/java/com/gitter/command/impl/InitCommand.java` (create `.gitter`, `HEAD` → `ref: refs/heads/main`, empty `refs/heads/main` or unborn state per design, default branch `main` per `research.md`)
- [x] T021 [US1] Implement `TreeBuilder.java` in `src/main/java/com/gitter/object/TreeBuilder.java` (build tree object ids from staged index entries and working tree paths)
- [x] T022 [US1] Implement `AddCommand.java` in `src/main/java/com/gitter/command/impl/AddCommand.java` (blob write + index update; paths under repo root; acquire lock)
- [x] T023 [US1] Implement `WorkingTreeStatus.java` in `src/main/java/com/gitter/repo/WorkingTreeStatus.java` (compare HEAD tree vs index vs working files for display)
- [x] T024 [US1] Implement `StatusCommand.java` in `src/main/java/com/gitter/command/impl/StatusCommand.java` (human-readable staged/unstaged sections; acquire read-consistent snapshot)
- [x] T025 [US1] Implement `CommitCommand.java` in `src/main/java/com/gitter/command/impl/CommitCommand.java` (build tree, write commit object, move branch ref, clear index per MVP rules in `data-model.md`; author from `research.md`; reject empty message / nothing staged; acquire lock)
- [x] T026 [US1] Implement integration test `InitAddStatusCommitIT.java` in `src/test/java/com/gitter/integration/InitAddStatusCommitIT.java` (assert key stdout/stderr patterns via regex per `contracts/cli-commands.md`)

**Checkpoint**: MVP — local versioning core works

---

## Phase 4: User Story 2 — Learn available commands (Priority: P2)

**Goal**: `help` lists and explains all eight commands (`spec.md` FR-001, FR-002)

**Independent Test**: `help` with no args lists eight names; `help <cmd>` returns usage text

### Implementation for User Story 2

- [x] T027 [US2] Implement `HelpCommand.java` in `src/main/java/com/gitter/command/impl/HelpCommand.java` (or Picocli mixin) so `help` and `help <command>` satisfy `contracts/cli-commands.md`
- [x] T028 [US2] Implement integration test `HelpCommandIT.java` in `src/test/java/com/gitter/integration/HelpCommandIT.java` (regex: all eight commands in root help output)

**Checkpoint**: Discoverability complete

---

## Phase 5: User Story 3 — Inspect project history (Priority: P3)

**Goal**: `log` lists commits newest-first (or documented order), empty repo message (`spec.md` FR-007)

**Independent Test**: Two commits with different messages → `log` shows both; fresh repo → friendly empty message

### Implementation for User Story 3

- [x] T029 [US3] Implement `CommitLog.java` in `src/main/java/com/gitter/repo/CommitLog.java` (walk parents from branch tip, parse commit objects)
- [x] T030 [US3] Implement `LogCommand.java` in `src/main/java/com/gitter/command/impl/LogCommand.java`
- [x] T031 [US3] Implement integration test `LogCommandIT.java` in `src/test/java/com/gitter/integration/LogCommandIT.java` (multi-commit and empty-history cases)

**Checkpoint**: History visible

---

## Phase 6: User Story 4 — Undo or move position in history (Priority: P4)

**Goal**: `reset` with default mixed mode moves branch and adjusts index per `spec.md` FR-008 and `research.md`

**Independent Test**: Two commits → `reset` to first → branch and index match design; unknown ref → error, repo unchanged

### Implementation for User Story 4

- [x] T032 [US4] Implement `ResetCommand.java` in `src/main/java/com/gitter/command/impl/ResetCommand.java` (mixed default; validate ref; lock; no partial writes on failure)
- [x] T033 [US4] Implement integration test `ResetCommandIT.java` in `src/test/java/com/gitter/integration/ResetCommandIT.java`

**Checkpoint**: Reset semantics available

---

## Phase 7: User Story 5 — Switch branch or restore files (Priority: P5)

**Goal**: `checkout` switches branch tip to working tree; refuse dangerous overwrites per `spec.md` FR-009

**Independent Test**: Two branches with different file contents → checkout toggles working tree; uncommitted overwrite → non-zero exit

### Implementation for User Story 5

- [ ] T034 [US5] Implement `CheckoutCommand.java` in `src/main/java/com/gitter/command/impl/CheckoutCommand.java` (update `HEAD`, materialize tree to working tree, safety checks)
- [ ] T035 [US5] Implement integration test `CheckoutCommandIT.java` in `src/test/java/com/gitter/integration/CheckoutCommandIT.java` (branch switch + overwrite protection scenario)

**Checkpoint**: Branch switching complete

---

## Phase 8: Polish & Cross-Cutting Concerns

**Purpose**: Unit coverage, lock FR-011 verification, docs, contract alignment

- [x] T036 [P] Implement `ObjectStoreTest.java` in `src/test/java/com/gitter/object/ObjectStoreTest.java` (round-trip blob/tree/commit ids)
- [x] T037 [P] Implement `RepositoryLockIT.java` in `src/test/java/com/gitter/integration/RepositoryLockIT.java` (second process/thread cannot acquire lock while holder active; clear stderr message)
- [x] T038 [P] Add Javadoc to public types in `com.gitter.cli`, `com.gitter.command`, `com.gitter.repo`, `com.gitter.object`, `com.gitter.error` packages
- [x] T039 Execute manual steps in `specs/001-gitter-core-commands/quickstart.md` and update that file with any command-name or JAR path corrections discovered
- [x] T040 [P] Cross-check CLI output strings against regex tables in `specs/001-gitter-core-commands/contracts/cli-commands.md` and freeze golden substrings in tests

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1 (Setup)**: No dependencies — start immediately
- **Phase 2 (Foundational)**: Depends on Phase 1 — **blocks all user stories**
- **Phases 3–7 (US1–US5)**: All depend on Phase 2 completion
- **Phase 8 (Polish)**: Depends on Phase 7 (or at minimum Phase 3 for MVP polish)

### User Story Order

| Story | Depends on | Notes |
|-------|------------|--------|
| US1 (P1) | Foundational | MVP — no prior story |
| US2 (P2) | Foundational | Help can ship after US1 wiring exists; subcommands already registered in T018 |
| US3 (P3) | US1 | Needs commits from US1 |
| US4 (P4) | US1 | Needs commit history |
| US5 (P5) | US1 | Branches/commits from prior work; may reuse refs from US1 |

### Parallel Opportunities

- **Phase 1**: T002 and T003 in parallel after T001
- **Phase 2**: After T004–T007 done, T008 and T009 can proceed in parallel (different object types); T011 and T012 parallel once T010 patterns exist
- **Phase 8**: T036, T037, T038, T040 in parallel
- **Within US1**: T020 blocks T021–T025; T023 can proceed after T011 and T022 for status

### Parallel Example: Phase 2 (late)

```text
# After ObjectStore contract is stable:
Task: "Implement Tree.java in src/main/java/com/gitter/object/Tree.java"
Task: "Implement Commit.java in src/main/java/com/gitter/object/Commit.java"
```

---

## Implementation Strategy

### MVP First (User Story 1 only)

1. Complete Phase 1 and Phase 2
2. Complete Phase 3 (US1)
3. **STOP**: Run `InitAddStatusCommitIT` and manual `quickstart.md` slice
4. Demo MVP fat JAR

### Incremental Delivery

1. Setup + Foundational → runnable CLI skeleton
2. US1 → full local commit workflow
3. US2 → `help` polished
4. US3 → `log`
5. US4 → `reset`
6. US5 → `checkout`
7. Polish → lock + contract + Javadoc

---

## Task Summary

| Phase | Task IDs | Count |
|-------|----------|------:|
| Setup | T001–T003 | 3 |
| Foundational | T004–T019 | 16 |
| US1 | T020–T026 | 7 |
| US2 | T027–T028 | 2 |
| US3 | T029–T031 | 3 |
| US4 | T032–T033 | 2 |
| US5 | T034–T035 | 2 |
| Polish | T036–T040 | 5 |
| **Total** | **T001–T040** | **40** |

| User story | Task count |
|------------|------------:|
| US1 | 7 |
| US2 | 2 |
| US3 | 3 |
| US4 | 2 |
| US5 | 2 |

**Suggested MVP scope**: Complete through **T026** (Phase 3), then evaluate release.
