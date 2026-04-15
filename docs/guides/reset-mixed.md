# Phase 6 — `reset` (mixed mode)

Implements **mixed** reset per `specs/001-gitter-core-commands/research.md` §8:

- Moves **`HEAD`**’s branch (or detached **`HEAD`**) to the **target commit**
- Replaces the **index** with that commit’s **tree**
- Leaves the **working tree** files **unchanged**

**Revision:** full **64-character lowercase hex** commit id, or a **branch name** (e.g. `main`) resolving to `refs/heads/<name>`.

---

## Prerequisites

```bash
cd /path/to/gitter
mvn -q package -DskipTests
JAR=target/gitter-0.1.0-SNAPSHOT.jar
```

On **Windows `cmd`**, avoid `# comments` on the same line as `java -jar`.

---

## 1. Two commits, then reset to the first commit

```bash
DEMO=/tmp/gitter-reset-demo
rm -rf "$DEMO" && mkdir -p "$DEMO"

java -jar "$JAR" -C "$DEMO" init

echo "v1" > "$DEMO/f.txt"
java -jar "$JAR" -C "$DEMO" add f.txt
java -jar "$JAR" -C "$DEMO" commit -m "first"

echo "v2" > "$DEMO/f.txt"
java -jar "$JAR" -C "$DEMO" add f.txt
java -jar "$JAR" -C "$DEMO" commit -m "second"
```

Resolve the **first commit** id (parent of current tip). Example using **Python** (macOS/Linux):

```bash
TIP=$(tr -d '\n\r ' < "$DEMO/.gitter/refs/heads/main")
OBJ="$DEMO/.gitter/objects/${TIP:0:2}/${TIP:2}"
FIRST=$(python3 -c "
import sys
b = open(sys.argv[1], 'rb').read()
n = b.index(0)
body = b[n + 1:].decode('utf-8')
for ln in body.split('\n'):
    if ln.startswith('parent '):
        print(ln.split()[1])
        break
" "$OBJ")

java -jar "$JAR" -C "$DEMO" reset "$FIRST"
echo "reset exit=$?"
```

**Checks**

```bash
tr -d '\n\r ' < "$DEMO/.gitter/refs/heads/main"
java -jar "$JAR" -C "$DEMO" status
```

Expect:

- `reset exit=0`
- Ref file equals **`FIRST`**
- **Mixed** semantics: index matches **v1**; if `f.txt` still contains **v2**, **`status`** shows an **unstaged** change for `f.txt`

Align disk to index for a clean tree:

```bash
echo "v1" > "$DEMO/f.txt"
java -jar "$JAR" -C "$DEMO" status
```

---

## 2. Unknown ref — repo must not change

```bash
DEMO2=/tmp/gitter-reset-bad
rm -rf "$DEMO2" && mkdir -p "$DEMO2"

java -jar "$JAR" -C "$DEMO2" init
echo x > "$DEMO2/a.txt"
java -jar "$JAR" -C "$DEMO2" add a.txt
java -jar "$JAR" -C "$DEMO2" commit -m "one"

BEFORE=$(tr -d '\n\r ' < "$DEMO2/.gitter/refs/heads/main")
FAKE=aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa

java -jar "$JAR" -C "$DEMO2" reset "$FAKE"
echo "bad exit=$?"

AFTER=$(tr -d '\n\r ' < "$DEMO2/.gitter/refs/heads/main")
```

Expect: **non-zero** exit; **stderr** mentions **unknown** / **ref**; **`BEFORE` == `AFTER`**.

---

## 3. Reset using a branch name

If `refs/heads/main` points at the commit you want:

```bash
java -jar "$JAR" -C "$DEMO" reset main
```

Often a **no-op** when you are already on `main` with no other branches; useful when resolving to another branch tip once multiple branches exist.

---

## Automated test

```bash
mvn test -Dtest=ResetCommandIT
```
