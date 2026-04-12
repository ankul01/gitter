# CLI Contract: gitter

**Version**: 1 (aligned with `IndexRecord.version` conceptually; bump when stdout/stderr formats change incompatibly.)

Tests MUST capture **stdout** and **stderr** and assert with **regex** (Principle V). Below, `…` means arbitrary single-line detail; exit code **0** = success, **non-zero** = failure (use **1** for generic errors unless a dedicated code is documented).

## Invocation

```text
java -jar gitter.jar <command> [options] [arguments]
```

Program name for Picocli: `gitter`.

## Global behavior

| Rule | Description |
|------|-------------|
| G-1 | Errors and lock failures go to **stderr**; normal command output to **stdout**. |
| G-2 | Mutating commands fail fast if exclusive lock cannot be acquired; stderr matches `(?i)lock` or documented phrase `could not acquire repository lock`. |
| G-3 | Unknown subcommand → stderr contains `Unknown` or `Unmatched` (Picocli default) and non-zero exit. |

## help

| Case | Exit | stdout (pattern) |
|------|------|------------------|
| `gitter help` | 0 | `(?s).*(help\|init\|add\|status\|commit\|log\|reset\|checkout).*` |
| `gitter help <cmd>` | 0 | `(?s).*<cmd>.*` (usage for that command) |
| invalid cmd | non-zero | stderr non-empty |

## init

| Case | Exit | Notes |
|------|------|------|
| Success | 0 | stdout matches `(?i).*(initialized\|created).*\.gitter.*` or exact stable sentence chosen at impl time |
| Already repo | non-zero | stderr indicates existing repository |

## add

| Case | Exit |
|------|------|
| Paths staged | 0 |
| Path outside repo / missing | non-zero |

## status

| Case | Exit |
|------|------|
| Clean | 0 | stdout may say `nothing to commit` or list empty sections |
| Staged/unstaged | 0 | stdout lists **staged** and **unstaged** sections or equivalent |

## commit

| Case | Exit |
|------|------|
| Success | 0 | stdout confirms commit + short id optional: `[0-9a-f]{12,64}` |
| Nothing staged | non-zero | stderr mentions `nothing` or `staged` |
| Empty message | non-zero | stderr mentions `message` |

## log

| Case | Exit |
|------|------|
| Has commits | 0 | one line per commit minimum; includes message |
| Empty history | 0 | stdout matches `(?i).*(no commits\|empty).*` |

## reset

| Case | Exit |
|------|------|
| Valid ref | 0 | |
| Invalid ref | non-zero | stderr explains unknown ref |

## checkout

| Case | Exit |
|------|------|
| Branch exists | 0 | |
| Would lose changes (protected) | non-zero | stderr warns or refuses |

---

**Note**: Exact strings should be frozen in implementation and copied into tests; adjust regex column if copy is tightened.
