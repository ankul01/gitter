# [Feature / phase title]

Brief description of what this guide validates.

**Related tasks:** `specs/.../tasks.md` — T0xx…  
**Contract:** `specs/.../contracts/...` (if any)

## Prerequisites

```bash
cd /path/to/gitter
mvn -q package -DskipTests
JAR=target/gitter-0.1.0-SNAPSHOT.jar
```

## Manual scenario

Use a clean directory and consistent `-C`:

```bash
DEMO=/tmp/gitter-[feature]
rm -rf "$DEMO" && mkdir -p "$DEMO"
# ...
```

**Expected:** …

## Negative / edge cases

- …

## Automated tests

```bash
mvn test -Dtest=…
```

## Notes

- Windows `cmd`: avoid `#` comments on the same line as `java -jar …`.
