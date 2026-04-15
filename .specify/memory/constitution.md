<!--
Sync Impact Report
- Version: template placeholders → 1.0.0
- Principles: Replaced generic [PRINCIPLE_1..5] with six gitter-specific principles (see headings below).
- Added sections: Technology Stack & Tooling; Development Workflow & Quality Gates.
- Removed sections: None (template placeholders only).
- Templates: ✅ .specify/templates/plan-template.md | ✅ .specify/templates/spec-template.md | ✅ .specify/templates/tasks-template.md
- Follow-up: None (.specify/templates/commands/*.md not present in repo; N/A).
-->

# gitter Constitution

## Core Principles

### I. Command Pattern & CLI Extensibility

Every user-facing operation MUST be modeled as a discrete **command** with a single responsibility. New capabilities MUST be added by introducing new commands or extending the command hierarchy, not by enlarging unrelated classes. **Picocli** is the mandatory framework for argument parsing, help text, and exit codes. Rationale: predictable extension points keep a growing CLI maintainable and testable in isolation.

### II. Immutable Models & Serialization

Domain and transport types that cross layer boundaries MUST be **immutable Java records** (or equivalent immutable types where records are unsuitable). JSON persistence and interchange MUST use **Gson** with explicit adapters where needed; schemas MUST remain stable for stored repository metadata. Rationale: immutability eliminates whole classes of concurrency and state bugs in a CLI that manipulates trees of files.

### III. Content-Addressable Object Storage

Git objects (blobs, trees, commits, tags) MUST be stored in a **content-addressable** layout: object identity MUST be derived from the cryptographic hash of canonical object bytes, and retrieval MUST be by that key. On-disk layout MUST remain deterministic for a given set of objects. Rationale: this matches Git semantics and enables integrity verification and deduplication.

### IV. NIO.2 for All File System I/O

All new and refactored file and directory operations MUST use **java.nio.file** (`Path`, `Files`, `FileSystem`, streams from NIO). Legacy `java.io.File` MUST NOT appear in new code paths. Rationale: NIO.2 provides consistent error handling, symlink-aware behavior, and a modern API suited to repository operations.

### V. Exact Output Contracts & Regex-Tested Behavior

Human-readable and machine-readable CLI output (stdout/stderr, including progress and errors) MUST match documented formats **exactly**. Tests MUST assert outputs using **regular expressions** or equivalent stable matchers on captured streams; incidental whitespace or wording changes are breaking changes. Rationale: scripts and tests depend on stable output; regex tests catch regressions early.

### VI. Production Code Quality & Type Safety

Public API types and commands MUST have accurate **Javadoc** (summary, parameters, returns, thrown types where non-obvious). Errors MUST use a **hierarchy of custom checked or unchecked exceptions** with clear names; generic `Exception` or stringly-typed errors MUST NOT cross module boundaries. **Raw types and unchecked casts** are forbidden; warnings MUST be resolved or suppressed with documented justification. Rationale: maintainability and fail-fast diagnostics for a security-sensitive VCS tool.

## Technology Stack & Tooling

The following stack is **mandatory** unless a constitutional amendment explicitly replaces it:

| Concern | Choice |
|--------|--------|
| Language | Java 21 |
| Build | Apache Maven |
| CLI | Picocli |
| JSON | Gson |
| Unit/integration tests | JUnit 5 |

Dependency additions outside this table for core behavior MUST be justified in planning documents and reviewed for license and footprint.

## Development Workflow & Quality Gates

- **Plans**: Every implementation plan MUST include a Constitution Check that verifies adherence to principles I–VI before design is accepted.
- **Specifications**: Features that expose CLI output MUST define expected formats and link to or embed regex-oriented acceptance checks.
- **Tests**: Business logic MUST have JUnit 5 tests; output contracts MUST use stream capture + regex (Principle V). Prefer fast unit tests; use temporary directories via `java.nio.file` for filesystem scenarios.
- **Local guides**: Every implementation that changes user-visible CLI behavior (or its tests/workflows) MUST add or update markdown under **`docs/guides/`**, register the guide in **`docs/guides/README.md`**, and document build steps, manual verification, and relevant **`mvn test`** targets (see **`docs/guides/TEMPLATE-feature-guide.md`**).
- **Reviews**: Pull requests MUST confirm no new `java.io.File` usage, no raw types in new code, and Picocli-based entry points for user-facing commands.

## Governance

This constitution supersedes ad-hoc coding preferences for the gitter project. **Amendments** require: (1) an updated `.specify/memory/constitution.md` with version bump and Sync Impact Report; (2) propagation to dependent templates when principles change review gates or tooling; (3) team or maintainer acknowledgment for substantive rule changes.

**Versioning (this document)**: `MAJOR.MINOR.PATCH`. MAJOR: removal or incompatible redefinition of a principle. MINOR: new principle or materially expanded requirement. PATCH: clarifications and non-semantic edits.

**Compliance**: Active development (features, refactors touching CLI or storage) MUST be checked against this document before merge. Release readiness MUST include a spot check that build and tests run with Java 21 via Maven.

**Version**: 1.0.0 | **Ratified**: 2026-04-12 | **Last Amended**: 2026-04-12
