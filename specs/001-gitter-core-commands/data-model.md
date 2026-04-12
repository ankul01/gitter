# Data Model: gitter

All cross-layer persisted types are **immutable Java records** unless noted. Paths in the model are **POSIX-style relative strings** using `/`, normalized from NIO `Path` when saving.

## Repository

| Field | Description |
|-------|-------------|
| `root` | Absolute `Path` to working tree root (not persisted as object) |
| `gitterDir` | `root/.gitter` — metadata root |

**Validation**: `gitterDir` exists and is a directory after **init**.

## Object id

| Field | Description |
|-------|-------------|
| `hex` | 64 lowercase hex characters (SHA-256 of canonical object bytes) |

**Uniqueness**: Content-addressed; same bytes ⇒ same id.

## Object types

| Type | Purpose |
|------|---------|
| `BLOB` | File content snapshot |
| `TREE` | Directory listing (name → object id + mode) |
| `COMMIT` | Points to one tree; optional parents; message; author/committer |

## Loose object storage

| Field | Description |
|-------|-------------|
| `path` | `.gitter/objects/ab/cdef…` where `ab` = first 2 hex chars, remainder = last 62 hex chars |

## Index (`.gitter/index`)

Gson-serialized root record:

| Field | Type | Description |
|-------|------|-------------|
| `version` | `int` | Schema version (start at `1`) |
| `entries` | `List<IndexEntry>` | Staged paths |

**IndexEntry**

| Field | Type | Description |
|-------|------|-------------|
| `path` | `String` | Repo-relative normalized path |
| `blobId` | `String` | 64-hex blob id for staged content |
| `stage` | `int` | Stage slot (default `0` for single stage) |

**Rules**: **add** upserts entries; **commit** consumes entries to build tree and clears index for committed paths (per implementation choice: clear all or only committed — MVP: clear entire index after successful commit for simplicity).

## References

**HEAD** (`.gitter/HEAD`)

- **Symbolic**: text `ref: refs/heads/<name>`
- **Detached**: 64-hex commit id

**Branch ref** (`.gitter/refs/heads/<name>`)

| Content | Description |
|---------|-------------|
| Single line | 64-hex commit id (UTF-8, no newline preferred; tolerate one `\n`) |

## Commit (logical record)

| Field | Description |
|-------|-------------|
| `treeId` | Root tree object id |
| `parentIds` | Ordered list (first = first parent) |
| `author` | `Person` + epoch seconds + offset |
| `committer` | Same structure |
| `message` | Full commit message (non-blank per FR-006) |

**Person**

| Field | Description |
|-------|-------------|
| `name` | Display name |
| `email` | Email string |

## State transitions (branch + index)

1. **init**: create `.gitter`, `HEAD` → `ref: refs/heads/main`, empty refs, empty index optional.
2. **add**: index entries updated; blobs may be written when staging.
3. **commit**: new commit object; branch ref advances; index cleared or trimmed.
4. **reset**: branch and/or index and/or working tree per mode — must be atomic under lock.
5. **checkout**: move `HEAD` / branch ref; update working tree from tree id; conflict rules per spec.

## Lock

| Artifact | Description |
|----------|-------------|
| `.gitter/gitter.lock` | Lock file; exclusive **FileLock** held for duration of mutating command |
