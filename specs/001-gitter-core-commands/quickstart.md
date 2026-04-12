# gitter quickstart (planned)

## Prerequisites

- JDK **21**
- **Apache Maven** 3.9+

## Build

```bash
cd /path/to/gitter
mvn -q -DskipTests package
```

Shaded JAR path (after implementation): `target/gitter-<version>-shaded.jar` (exact name per `pom.xml`).

## Run

```bash
java -jar target/gitter-*-shaded.jar help
```

## Minimal session

```bash
mkdir demo && cd demo
java -jar /path/to/gitter.jar init
echo a > file.txt
java -jar /path/to/gitter.jar add file.txt
java -jar /path/to/gitter.jar status
java -jar /path/to/gitter.jar commit -m "first"
java -jar /path/to/gitter.jar log
```

## Repository layout

```text
demo/
├── .gitter/
│   ├── HEAD
│   ├── index              # JSON staging area
│   ├── gitter.lock        # present only while a mutating command holds the lock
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
