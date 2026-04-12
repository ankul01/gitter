# Implementation Plan: gitter core CLI commands

**Branch**: `001-gitter-core-commands` | **Date**: 2026-04-12 | **Spec**: [`spec.md`](./spec.md)

**Input**: Feature specification from `/specs/001-gitter-core-commands/spec.md`

## Summary

Deliver **gitter**, a local version-control CLI with eight commands (**help**, **init**, **add**, **status**, **commit**, **log**, **reset**, **checkout**) aligned with Git-like semantics. The implementation uses a **Java 21 Maven** project under **`com.gitter`**, **Picocli** for the user-facing CLI, **Gson** for the staging **index** JSON, **JUnit 5** for tests, and a **content-addressable object store** under `.gitter/objects/`. User operations follow a **Command** interface plus **registry** for discoverability and testing. **Mutating** commands take an **exclusive file lock** (per spec clarification) using **java.nio.file** / **FileChannel**. Distribution as a **fat JAR** via **maven-shade-plugin**.

## Technical Context

**Language/Version**: Java 21  
**Primary Dependencies**: Picocli 4.7.6, Gson 2.11.0, JUnit 5.11+ (JUnit Jupiter)  
**Storage**: Filesystem — `.gitter/objects/` (content-addressable blobs), `.gitter/index` (JSON staging area), `.gitter/refs/heads/<name>` (branch tips), `.gitter/HEAD` (current ref)  
**Testing**: JUnit 5; tests assert CLI output via captured stdout/stderr with **regex** (constitution); temp repos via `java.nio.file`  
**Target Platform**: CLI on macOS/Linux (Windows best-effort with same NIO APIs)  
**Project Type**: Single-module CLI (Maven), fat JAR executable  
**Performance Goals**: Interactive CLI; no hard SLA — operations proportional to repo size; lock acquisition fail-fast  
**Constraints**: Offline-only; no network (per spec); exclusive repo lock for mutating commands; NIO.2 only; immutable records for persisted DTOs  
**Scale/Scope**: Single-user local repos; typical project sizes up to tens of thousands of files (reasonable default)

## Constitution Check

*GATE: Passed before Phase 0 research. Re-checked after Phase 1 design (see below).*

| Principle | Evidence in this plan |
|-----------|------------------------|
| I — Command + Picocli | `GitterCommand` + registry; Picocli `@Command` subcommands delegating to command impls |
| II — Records + Gson | Index DTOs and config as **immutable records**; Gson for `.gitter/index` JSON |
| III — Content-addressable store | Objects stored under `.gitter/objects/<2-hex-prefix>/<62-hex-suffix>` (SHA-256) |
| IV — NIO.2 | All paths via `Path`, `Files`, `FileChannel` locking — no `java.io.File` |
| V — Output + regex tests | Contracts in `contracts/cli-commands.md`; tests match documented patterns |
| VI — Javadoc, exceptions, types | Layered `GitterException` hierarchy; no raw types |

**Post-design check (Phase 1)**: Data model, on-disk layout, and CLI contracts are consistent with principles I–VI. No violations; Complexity Tracking left empty.

## Project Structure

### Documentation (this feature)

```text
specs/001-gitter-core-commands/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── cli-commands.md
└── tasks.md              # Phase 2 — /speckit.tasks
```

### Source Code (repository root)

Maven default layout, base package **`com.gitter`**:

```text
pom.xml
src/main/java/com/gitter/
├── cli/
│   └── GitterApplication.java       # Picocli entry: @Command, subcommands
├── command/
│   ├── GitterCommand.java           # Functional contract for run + metadata
│   ├── CommandContext.java          # repo root Path, stdout/stderr PrintStreams
│   ├── CommandRegistry.java         # name → command (for help + tests)
│   └── impl/                        # InitCommand, AddCommand, …
├── repo/
│   ├── Repository.java              # open/discover .gitter, lock lifecycle
│   ├── RepositoryLock.java          # exclusive lock file .gitter/gitter.lock
│   ├── Refs.java                    # HEAD + refs/heads/*
│   ├── Index.java                   # load/save Gson index
│   └── WorkingTreeStatus.java       # diff vs index vs HEAD (conceptual)
├── object/
│   ├── ObjectStore.java             # read/write loose objects by id
│   ├── ObjectType.java              # BLOB, TREE, COMMIT
│   ├── Blob.java / Tree.java / Commit.java  # records + serialization bytes
│   └── Hashing.java                 # SHA-256, canonical bytes
└── error/
    └── GitterException.java         # + specific subclasses

src/test/java/com/gitter/
├── command/                         # unit tests per command
├── object/                          # hashing + serialization
├── integration/                     # end-to-end CLI in temp dirs
└── support/
    └── CliTestSupport.java          # ProcessBuilder or picocli CommandLine in-memory
```

**Structure Decision**: Single Maven module; fat JAR shades dependencies with **`com.gitter.cli.GitterApplication`** (or equivalent) as **`Main-Class`**.

## Complexity Tracking

> No constitution violations required for this design.

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| — | — | — |
