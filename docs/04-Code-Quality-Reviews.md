# String Formatter — Code Quality Reviews

| | |
|---|---|
| **Owner** | System Architect |
| **Process** | Each role's branch (`server`, `client`, `testing`, `documentation`) is merged into `main` through a **Pull Request**. The architect reviews it using the checklist below and leaves comments on GitHub. Each review is also summarised in the log (§3). |

The GitHub PR comments are your strongest **evidence** for the presentation: screenshot two or three good ones, showing an issue you found and the commit that fixed it.

## 1. Coding standards (agreed by the team)

| Area | Standard |
|---|---|
| Naming | Classes `PascalCase`, methods/variables `camelCase`, constants `CONSTANT_CASE`, packages as named in the spec (`StringFormatterApp.server`) |
| JavaDoc | Every public class, interface, constructor and method has JavaDoc with `@param`, `@return`, `@throws` where relevant. Class JavaDoc has `@author` |
| Encapsulation | All fields `private` (or `private final`); no public mutable state; getters only where needed |
| Constants | No magic numbers/strings. Protocol words, ports and limits come from `shared.Protocol` / `StatusCode` |
| Exceptions | No empty `catch` blocks. No `catch (Exception e)` except the one catch in the server loop. `StringFormatterException` always carries a `StatusCode` |
| Collections | Use the collections named in the spec (`ArrayList`, `Stack`, `HashMap`) with generics everywhere (no raw types) |
| Methods | Each method does one thing; aim for under ~30 lines; no duplicated logic (use `WordSplitter` and the `shared` package) |
| Resources | Sockets, readers and writers closed with try-with-resources |
| Formatting | 4-space indent, braces on every `if`/`for`, one statement per line, IDE auto-format before commit |
| Output | No leftover debugging prints. Use the framework's `outputln()` for real messages |
| Git | Small commits; message format `type(scope): summary`, e.g. `feat(server): add APPLY handler`, `fix(client): show hint for 409 errors`, `docs(spec): v1.1 add DOT style` |

## 2. Review checklist (copy into each PR review)

```
[ ] Implements the spec section(s): ______ exactly (commands, codes, payload format)
[ ] Naming conventions followed
[ ] JavaDoc present and meaningful on all public members
[ ] Fields private; encapsulation respected
[ ] No magic numbers/strings; uses Protocol/StatusCode
[ ] Exceptions handled correctly; no empty catch; correct status codes
[ ] Collections used appropriately, generics, interface types
[ ] No duplicated code; methods short and single-purpose
[ ] Resources closed (try-with-resources)
[ ] Comments explain "why", not "what"; no commented-out code
[ ] Builds with no warnings; all JUnit tests pass
[ ] Matches the UML (or UML change noted)
```

## 3. Review log

Severity: **Major** (breaks spec/protocol or crashes), **Minor** (good-practice issue), **Style** (cosmetic).

### Review R1: Shared module

| Field | Value |
|---|---|
| Date | |
| Author reviewed | Architect (peer-reviewed by: ______) |
| Branch / PR | `documentation` / PR #__ |
| Files | `Command.java`, `StatusCode.java`, `Protocol.java`, `ConfigReader.java` |

| # | File:line | Severity | Finding | Action | Fixed in commit |
|---|---|---|---|---|---|
| 1 | | | | | |

**Outcome:** Approved / Changes requested

### Review R2: Server, formatting package

| Field | Value |
|---|---|
| Date | |
| Author reviewed | Server programmer |
| Branch / PR | `server` / PR #__ |
| Files | |

| # | File:line | Severity | Finding | Action | Fixed in commit |
|---|---|---|---|---|---|
| 1 | | | | | |

**Outcome:**

### Review R3: Server, StringFormatterServer and ClientSession

| # | File:line | Severity | Finding | Action | Fixed in commit |
|---|---|---|---|---|---|
| 1 | | | | | |

### Review R4: Client

| # | File:line | Severity | Finding | Action | Fixed in commit |
|---|---|---|---|---|---|
| 1 | | | | | |

### Review R5: JUnit tests

Extra checks for tests: one behaviour per test method, descriptive names (`applyBeforeLoadReturns409`), story tests use `@Order` (spec §10), tests that need a new user open a fresh connection, every status code in spec §3.3 covered at least once.

| # | File:line | Severity | Finding | Action | Fixed in commit |
|---|---|---|---|---|---|
| 1 | | | | | |

### Review R6: Final pre-submission review (whole codebase)

| # | File:line | Severity | Finding | Action | Fixed in commit |
|---|---|---|---|---|---|
| 1 | | | | | |

## 4. Summary metrics (for presentation slide)

| Review | Major | Minor | Style | All resolved? |
|---|---|---|---|---|
| R1 | | | | |
| R2 | | | | |
| R3 | | | | |
| R4 | | | | |
| R5 | | | | |
| R6 | | | | |
| **Total** | | | | |
