# Research: gitter core CLI

## 1. Object identity and layout

**Decision**: Use **SHA-256** of canonical object bytes (hex, lowercase). Store loose objects at  
`.gitter/objects/<2-hex-prefix>/<remaining-62-hex>` (64 hex chars total → 2 + 62 split).

**Rationale**: Strong integrity; deterministic paths; simple to implement without packfiles for MVP.

**Alternatives considered**: SHA-1 (Git-compatible but weaker); single flat `objects/<fullhash>` directory (simpler but huge directories hurt performance on some FS).

## 2. Object serialization formats

**Decision**:

- **Blob**: raw file bytes; object header line `blob <size>\0` then bytes (Git-style header) before hashing **or** hash raw bytes only — **use Git-style header + body** for canonical commits/trees; **blob** content matches Git convention: `blob <n>\0` + data.
- **Tree**: sorted UTF-8 path segments; MVP stores each entry as text: `<mode> <name> <64-hex-tree-or-blob-id>` one per line (LF-separated), hashed as canonical UTF-8 bytes (document exact grammar in `ObjectStore` javadoc).
- **Commit**: text format `tree <hex>\nparent <hex>\n…\nauthor …\ncommitter …\n\n<message>`.

**Rationale**: Familiar semantics; easy to debug; aligns with “git-like” spec.

**Alternatives considered**: JSON-only objects (rejected: not content-addressable canonical byte identity across tools).

## 3. Staging index (JSON)

**Decision**: Single file `.gitter/index` — Gson-serialized **immutable** record root, e.g. `IndexRecord(List<StagedPath> entries)` with path (posix-style relative), blob id, optional stage number.

**Rationale**: Constitution requires Gson for index; human-inspectable for debugging.

**Alternatives considered**: Binary index (faster, harder to inspect); SQLite (rejected: heavy for MVP).

## 4. References and HEAD

**Decision**:

- `.gitter/HEAD` — either `ref: refs/heads/main` or direct object id (detached).
- `.gitter/refs/heads/<name>` — UTF-8 file containing **one** 64-hex commit id.

**Rationale**: Matches Git mental model; simple file I/O.

**Alternatives considered**: Single `branches.json` (rejected: user asked `refs/heads/<name>` files).

## 5. Exclusive repository lock

**Decision**: Create `.gitter/gitter.lock` when acquiring lock; use **`FileChannel.open(..., CREATE, WRITE)`** + **`FileLock`** (exclusive). Mutating commands: **init** (when not bare—always for this CLI), **add**, **commit**, **reset**, **checkout**. Release in `finally`.

**Rationale**: Satisfies FR-011; standard JDK API; clear error if lock held.

**Alternatives considered**: `Files.createFile` lock via atomic create (less portable); DB locks (rejected).

## 6. Author / committer metadata

**Decision**: Read **`user.name`** / **`user.email`** from Java system properties `gitter.user.name`, `gitter.user.email`, falling back to **`GITTER_USER_NAME`**, **`GITTER_USER_EMAIL`** environment variables, then defaults `gitter` / `gitter@localhost`.

**Rationale**: Spec did not mandate Git config compatibility; explicit overrides keep tests deterministic.

**Alternatives considered**: Parse `~/.gitconfig` (deferred: scope creep).

## 7. Default branch name

**Decision**: **`main`** created on **init**; `HEAD` points to `ref: refs/heads/main`.

**Rationale**: Industry default; matches user expectations.

## 8. Reset modes (MVP)

**Decision**: Implement **mixed** as default (`--mixed`): move branch to target commit, reset index to match that tree, leave working tree as-is unless documented otherwise. Optional **soft** / **hard** if time permits — document in tasks.

**Rationale**: Matches spec assumption (“mixed” default).

## 9. Checkout scope (MVP)

**Decision**: **Branch switch** by name (`checkout <branch>`). **Path checkout** from a commit (`checkout <commit> -- <path>`) as stretch if not blocking MVP.

**Rationale**: Spec lists both; branch switch unblocks User Story 5 minimally.

## 10. Build and distribution

**Decision**: **maven-shade-plugin** with `createDependencyReducedPom=false` (or standard), main class `com.gitter.cli.GitterApplication`, attached classifier `shaded` optional — single runnable JAR for `java -jar`.

**Rationale**: User requirement; simple distribution.

## 11. Picocli + command registry

**Decision**: Each subcommand is a Picocli `@Command` class implementing **`GitterCommand`**; **`CommandRegistry`** registers instances for **help** enumeration and unit tests without full CLI parse.

**Rationale**: Satisfies “interface + registry” + constitution Picocli mandate.
