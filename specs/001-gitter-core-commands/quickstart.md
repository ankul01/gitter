# gitter quickstart

## Prerequisites

- **JDK 21** (matches `maven.compiler.release` in `pom.xml`)
- **Apache Maven** 3.9+

## Build

```bash
cd /path/to/gitter
mvn -q package -DskipTests
```

Runnable **shaded JAR** (this repo):

```text
target/gitter-0.1.0-SNAPSHOT.jar
```

There is no `*-shaded.jar` classifier; the shade plugin attaches the main artifact at the path above.

## Run

Global working directory (same idea as `git -C`):

```bash
java -jar target/gitter-0.1.0-SNAPSHOT.jar help
java -jar target/gitter-0.1.0-SNAPSHOT.jar -C /path/to/repo init
```

## Minimal session

```bash
DEMO=/tmp/gitter-demo
rm -rf "$DEMO" && mkdir -p "$DEMO"
JAR=/path/to/gitter/target/gitter-0.1.0-SNAPSHOT.jar

java -jar "$JAR" -C "$DEMO" init
echo a > "$DEMO/file.txt"
java -jar "$JAR" -C "$DEMO" add file.txt
java -jar "$JAR" -C "$DEMO" status
java -jar "$JAR" -C "$DEMO" commit -m "first"
java -jar "$JAR" -C "$DEMO" log
```

On **Windows `cmd.exe`**, do not put `# comments` on the same line as `java -jar` (they are passed as arguments).

## Repository layout

```text
demo/
├── .gitter/
│   ├── HEAD
│   ├── index              # JSON staging area
│   ├── gitter.lock        # present while a mutating command holds the lock
│   ├── objects/           # content-addressable loose objects
│   └── refs/
│       └── heads/
│           └── main
└── file.txt
```

## Tests

```bash
mvn test
```

## Contracts

CLI stdout/stderr patterns: **[contracts/cli-commands.md](./contracts/cli-commands.md)**.
