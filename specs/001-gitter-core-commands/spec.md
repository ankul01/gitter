# Feature Specification: gitter core CLI commands

**Feature Branch**: `001-gitter-core-commands`  
**Created**: 2026-04-12  
**Status**: Draft  
**Input**: User description: "Build a CLI tool called gitter similar to git. It must support 8 commands: help, init, add, status, commit, log, reset, checkout."

## Clarifications

### Session 2026-04-12

- Q: How should gitter behave when two terminals or processes use the same repository at once? → A: Option B — commands that mutate repository state MUST acquire an exclusive repository lock; another concurrent process MUST receive a clear failure (not silent corruption) if it cannot acquire the lock.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Create a repository and record snapshots (Priority: P1)

A developer wants to turn a project folder into a version-controlled workspace, stage file changes, see what is about to be committed, and save a named snapshot so work is not lost.

**Why this priority**: Without init, add, status, and commit, the product does not deliver version control; this is the minimum viable product.

**Independent Test**: Run in an empty or sample directory: initialize, change files, stage, verify status reflects staged vs unstaged work, then commit with a message and confirm the repository records the snapshot.

**Acceptance Scenarios**:

1. **Given** a directory that is not yet a gitter repository, **When** the user runs init, **Then** the tool creates the repository metadata needed for later commands and reports success without altering unrelated files outside the repository root.
2. **Given** a repository with modified or new files, **When** the user stages specific paths, **Then** status shows those paths as staged and leaves unstaged changes visible separately.
3. **Given** staged changes, **When** the user commits with a non-empty message, **Then** a new snapshot is recorded and status shows a clean working tree for those paths unless new edits exist.

---

### User Story 2 - Learn available commands (Priority: P2)

A user wants to see what gitter can do and how to invoke each command without reading external documentation first.

**Why this priority**: Discoverability reduces support burden and mistakes; it is essential but can ship after the core workflow exists.

**Independent Test**: Invoke help with no arguments and with a specific subcommand name; output lists all eight commands and gives usage hints that match actual command names.

**Acceptance Scenarios**:

1. **Given** gitter is installed, **When** the user runs help with no subcommand, **Then** the output summarizes all supported commands (help, init, add, status, commit, log, reset, checkout).
2. **Given** a user needs detail for one command, **When** they request help for that command, **Then** the output describes purpose, required arguments, and common options in plain language.

---

### User Story 3 - Inspect project history (Priority: P3)

A developer wants to see past snapshots in chronological order to understand what changed over time.

**Why this priority**: History is core to version control value but requires at least one commit from User Story 1.

**Independent Test**: After two or more commits with distinct messages, run log and verify ordering from newest to oldest (or documented order) and that each entry identifies the snapshot.

**Acceptance Scenarios**:

1. **Given** a repository with multiple commits, **When** the user runs log, **Then** they see a list of commits with enough information to distinguish them (for example message and position in history).
2. **Given** a repository with no commits yet, **When** the user runs log, **Then** the tool responds with a clear message that there is nothing to show rather than failing unexpectedly.

---

### User Story 4 - Undo or move the current position in history (Priority: P4)

A developer wants to move the current branch pointer backward or adjust the staging area to recover from mistakes, similar to familiar version-control workflows.

**Why this priority**: Reset is powerful and depends on commits existing; it should be available after basic workflows work.

**Independent Test**: Create commits, then reset with documented modes (see assumptions), and verify HEAD and staging area match the chosen mode’s semantics.

**Acceptance Scenarios**:

1. **Given** at least one commit, **When** the user requests reset to a prior snapshot using the default mode, **Then** the working tree, staging area, and branch pointer change only as defined for that mode.
2. **Given** invalid targets (for example unknown snapshot reference), **When** the user runs reset, **Then** the tool fails with a readable error and leaves the repository unchanged.

---

### User Story 5 - Switch branch or restore files (Priority: P5)

A developer wants to switch which line of work is active or restore paths to match a recorded snapshot.

**Why this priority**: Checkout combines branch switching and file restoration; it depends on branches or commits existing and overlaps with reset semantics.

**Independent Test**: Create two branches with different file contents; checkout each branch and confirm the working tree matches. Restore a file from a known snapshot when supported.

**Acceptance Scenarios**:

1. **Given** two branches with different content, **When** the user checks out one branch by name, **Then** the working tree reflects that branch’s tip state.
2. **Given** uncommitted changes that would be overwritten, **When** the user attempts checkout, **Then** the tool warns or refuses per documented safety rules rather than silently losing work.

---

### Edge Cases

- Running init inside a directory that is already a gitter repository.
- Running add with paths that do not exist, or outside the repository root.
- Commit with an empty message or with nothing staged.
- Status in a repository with many nested directories or no tracked files yet.
- Log, reset, or checkout when the repository is corrupt or metadata is missing.
- Concurrent use: two processes run mutating commands on the same repository at once — the second MUST fail with a clear lock message while the first holds the exclusive lock (no silent interleaving).

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: gitter MUST expose exactly these eight commands as first-class entry points: help, init, add, status, commit, log, reset, checkout.
- **FR-002**: **help** MUST describe available commands and MUST provide command-specific usage when a command name is supplied.
- **FR-003**: **init** MUST create repository metadata at the chosen root and MUST NOT require a network connection.
- **FR-004**: **add** MUST stage changes for the next commit for the paths the user specifies and MUST report errors for invalid paths clearly.
- **FR-005**: **status** MUST show staged versus unstaged changes relative to the last snapshot in a human-readable form.
- **FR-006**: **commit** MUST create a new snapshot from the staged content with a user-supplied message and MUST refuse commits when there is nothing staged or the message is missing (per documented rules).
- **FR-007**: **log** MUST list commits in a documented order (default: newest first) and MUST handle the empty-history case gracefully.
- **FR-008**: **reset** MUST move the branch pointer and adjust staging and/or working tree only according to documented modes and targets; invalid references MUST fail without corrupting the repository.
- **FR-009**: **checkout** MUST switch the active branch or restore paths to match a snapshot as documented, and MUST not discard uncommitted work without explicit user intent if such protection is advertised.
- **FR-010**: Every command MUST clearly indicate whether it succeeded or failed, and failure cases MUST explain what went wrong without claiming success.
- **FR-011**: **init**, **add**, **commit**, **reset**, and **checkout** MUST acquire an exclusive lock on the repository before mutating metadata or the working tree; if the lock is held by another process, the command MUST fail with a clear message and MUST NOT apply partial updates.

### Key Entities *(include if feature involves data)*

- **Repository**: Root directory containing gitter metadata and object storage for one project.
- **Commit**: Immutable snapshot identified by a unique reference, with author metadata, message, parent pointer, and tree of file contents.
- **Branch**: Named pointer to a commit representing a line of development.
- **Index (staging area)**: Set of paths and content intended for the next commit.
- **Working tree**: Actual files on disk as edited by the user, which may differ from the index and last commit.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A new user can initialize a repository, stage files, view status, and create a first commit in under five minutes using only help text and command output (measured by guided usability test or checklist).
- **SC-002**: After three commits, 100% of sampled users can identify the newest commit using log in a usability test (small-sample threshold, for example 5 of 5).
- **SC-003**: Reviewers can agree on pass or fail for each of the eight commands on both happy paths and the listed edge cases using only what a user would see and whether the intended effect occurred.
- **SC-004**: No more than one critical defect (data loss or silent wrong snapshot) is reported in internal testing before release; any such defect blocks release.

## Assumptions

- **Scope**: This specification covers local version control only; network operations (clone, fetch, push, pull) are out of scope unless added by a future feature.
- **Semantics**: Command behavior aligns with common Git user expectations where names match (init, add, status, commit, log, reset, checkout); exact flag parity with Git is not required but behavior must be documented.
- **Reset modes**: Reset supports at least a default mode equivalent to Git’s mixed reset (move branch, adjust staging) and documents how to request stricter or working-tree-changing modes if offered.
- **Reference material**: The file "Question Bank- People Leadership.pdf" was not used to derive product behavior for gitter; if product tie-in was intended, requirements will need a follow-up clarification.
- **Users**: Single developer on a trusted machine; enterprise policy and multi-user server scenarios are out of scope.
