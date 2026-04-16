# Local testing by phase

Map **tasks / phases** to **manual commands** and **`mvn test`** targets. Run from the **repository root** unless noted.

## Prerequisites (all phases)

- **Java 21+** (`java -version`)
- **Maven 3.9+** (`mvn -version`)

```bash
cd /path/to/gitter
mvn -q package -DskipTests
export JAR=target/gitter-0.1.0-SNAPSHOT.jar # adjust for Windows: set JAR=...
```

Use a **fresh directory** per scenario and the **same** `-C <dir>` for every command in that scenario.

### Troubleshooting

- **Maven “WARNING” lines (Jansi / Unsafe):** Usually harmless if the build exits **0** and `target/gitter-0.1.0-SNAPSHOT.jar` exists.
- **Windows `cmd.exe`:** Do **not** put `# comment` on the same line as `java -jar ...`. `#` is not a line comment in `cmd`; extra words become Picocli arguments (`Unmatched arguments`).
- **No output from `java -jar`:** Rebuild after pulling latest; stdout is wired through Picocli writers with explicit flushing.
- **`add` is silent on success:** Exit **0** with no stdout is normal; use **`status`** to see staged paths.

---

## Phase 1 — Setup (T001–T003)

**Goal:** Project builds; shaded JAR exists.

```bash
mvn -q package -DskipTests
test -f target/gitter-0.1.0-SNAPSHOT.jar && echo OK
```

Optional:

```bash
java -jar "$JAR" --version
```

---

## Phase 2 — Foundational (T004–T019)

**Goal:** CLI starts; subcommands are registered.

```bash
java -jar "$JAR" help
```

Expect a **Commands:** section including: `help`, `init`, `add`, `status`, `commit`, `log`, `reset`, `checkout`.

**Automated**

```bash
mvn test -Dtest=CliTestSupportTest
```

---

## Phase 3 — US1: init / add / status / commit (T020–T026)

**Goal:** Repository layout under `.gitter`; stage, commit, clean status.

```bash
DEMO=/tmp/gitter-p3
rm -rf "$DEMO" && mkdir -p "$DEMO"

java -jar "$JAR" -C "$DEMO" init
test -d "$DEMO/.gitter"

echo "hello" > "$DEMO/readme.txt"
java -jar "$JAR" -C "$DEMO" add readme.txt
# Or stage the whole tree: java -jar "$JAR" -C "$DEMO" add .
java -jar "$JAR" -C "$DEMO" status

java -jar "$JAR" -C "$DEMO" commit -m "first"
java -jar "$JAR" -C "$DEMO" status
```

**Automated**

```bash
mvn test -Dtest=InitAddStatusCommitIT
```

---

## Phase 4 — US2: help (T027–T028)

**Goal:** Root help lists commands; per-command help; unknown command fails.

```bash
java -jar "$JAR" help
java -jar "$JAR" help init
java -jar "$JAR" help not-a-command
echo "exit=$?"
```

Expect: first two exit **0**; last **non-zero** with non-empty **stderr**.

**Automated**

```bash
mvn test -Dtest=HelpCommandIT
```

---

## Phase 5 — US3: log (T029–T031)

**Goal:** Empty history message; two commits shown **newest first**.

```bash
DEMO=/tmp/gitter-p5
rm -rf "$DEMO" && mkdir -p "$DEMO"

java -jar "$JAR" -C "$DEMO" init
java -jar "$JAR" -C "$DEMO" log

echo a > "$DEMO/f.txt"
java -jar "$JAR" -C "$DEMO" add f.txt
java -jar "$JAR" -C "$DEMO" commit -m "first"

echo b > "$DEMO/f.txt"
java -jar "$JAR" -C "$DEMO" add f.txt
java -jar "$JAR" -C "$DEMO" commit -m "second"

java -jar "$JAR" -C "$DEMO" log
```

**Automated**

```bash
mvn test -Dtest=LogCommandIT
```

---

## Phase 6 — US4: reset — mixed (T032–T033)

**Short version:** see [reset-mixed.md](./reset-mixed.md).

**Automated**

```bash
mvn test -Dtest=ResetCommandIT
```

---

## Phase 7 — US5: checkout (T034–T035)

**Goal:** Create/switch branches (`-b`, existing ref), refuse branch switch when staged/unstaged changes would be overwritten, restore a tracked file from `HEAD`.

```bash
DEMO=/tmp/gitter-p7
rm -rf "$DEMO" && mkdir -p "$DEMO"

java -jar "$JAR" -C "$DEMO" init
java -jar "$JAR" -C "$DEMO" checkout -b feature
java -jar "$JAR" -C "$DEMO" checkout missing_branch   # stderr: does not exist
```

**Add** accepts directories and `.` (recursive file staging) and glob patterns such as `*.md` (per directory segment).

**Status** includes an **Untracked files:** section when there are paths not in the index or `HEAD` tree.

**Reset** accepts **`HEAD`** and **`HEAD~n`** (first-parent ancestry) in addition to full object ids and branch names.

**Automated**

```bash
mvn test -Dtest=CheckoutCommandIT
```

---

## Phase 8+ — Full regression

```bash
mvn test
```

Covers polish items: object read integrity (`ObjectStoreTest`), `CommitLog` cycle guard, CLI execution errors without stack traces for common failures (`GitterApplication`), and `RepositoryAlreadyExistsException` on duplicate `init`.

---

## IT classes quick reference

| Phase | Focus | Command |
|-------|--------|---------|
| 2 | CLI smoke | `mvn test -Dtest=CliTestSupportTest` |
| 3 | Core workflow | `mvn test -Dtest=InitAddStatusCommitIT` |
| 4 | Help | `mvn test -Dtest=HelpCommandIT` |
| 5 | Log | `mvn test -Dtest=LogCommandIT` |
| 6 | Reset | `mvn test -Dtest=ResetCommandIT` |
| 7 | Checkout | `mvn test -Dtest=CheckoutCommandIT` |
