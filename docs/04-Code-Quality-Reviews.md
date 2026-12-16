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
| Date | 16/12/2026 |
| Author reviewed | Architect |
| Branch / PR | `documentation` / PR #1 |
| Files | `Command.java`, `StatusCode.java`, `Protocol.java`, `ConfigReader.java` |

| # | File:line | Severity | Finding | Action | Fixed in commit |
|---|---|---|---|---|---|
| 1 | `ConfigReader.java:40` | Style | Prints with `System.out.println` instead of the framework's `outputln()` | Accepted: `ConfigReader` is not an `Application`, so it has no `outputln()` | n/a |

**Outcome:** Approved

### Review R2: Server, formatting package

| Field | Value |
|---|---|
| Date | 16/12/2026 |
| Author reviewed | Server programmer |
| Branch / PR | `server` / PR #2 |
| Files | `Formatter`, `TextFormatter`, `IdentifierFormatter`, 11 formatter classes, `WordSplitter`, `FormatterList`, `StyleDetector` |

| # | File:line | Severity | Finding | Action | Fixed in commit |
|---|---|---|---|---|---|
| 1 | `StyleDetector.java:36` | Minor | `detect()` declares `throws StringFormatterException`, which the UML did not show (it reuses `FormatterList.find`) | Kept the code; updated the UML | `1c30cea` |
| 2 | `IdentifierFormatter.java:72` | Minor | Extra helper `joinWithSeparator` not in the UML (good reuse: 4 styles share it) | Kept the code; updated the UML | `1c30cea` |

**Outcome:** Approved. Every example in spec §5 gives the right answer (54 unit tests).

### Review R3: Server, StringFormatterServer and ClientSession

| Field | Value |
|---|---|
| Date | 16/12/2026 |
| Author reviewed | Server programmer |
| Branch / PR | `server` / PR #2 |

| # | File:line | Severity | Finding | Action | Fixed in commit |
|---|---|---|---|---|---|
| 1 | `StringFormatterServer.java:108, 284` | Minor | Extra private helpers `handleCommand`, `loadText`, `checkBuffer` not in the UML | Kept (they remove duplicated code); updated the UML | `1c30cea` |
| 2 | `ClientSession.java:136, 170` | Style | `Stack.remove(0)` to drop the oldest item is O(n) | Accepted: lists hold at most 20 items | n/a |

**Outcome:** Approved. Rule 1 and Rule 2 (spec §3.4) followed; error order matches spec §3.3.

### Review R4: Client

| Field | Value |
|---|---|
| Date | 16/12/2026 |
| Author reviewed | Client programmer |
| Branch / PR | `client` / PR #3 |

| # | File:line | Severity | Finding | Action | Fixed in commit |
|---|---|---|---|---|---|
| 1 | `ErrorPrinter.java:57` | Style | 409 hint repeats the server's own advice ("use LOAD first - type 'load …'") | Accepted (UAT defect D-01) | n/a |
| 2 | `StringFormatterClient.java:265` | Minor | `loadfile` sends the whole file before the server checks the 10,000-character limit | Accepted as a known limitation: the server still replies 413 correctly | n/a |

**Outcome:** Approved. All commands in spec §7.2 behave as written (UAT 25/25).

### Review R5: JUnit tests

Extra checks for tests: one behaviour per test method, descriptive names (`applyBeforeLoadReturns409`), story tests use `@Order` (spec §10), tests that need a new user open a fresh connection, every status code in spec §3.3 covered at least once.

| Field | Value |
|---|---|
| Date | 16/12/2026 |
| Author reviewed | Test engineer |
| Branch / PR | `testing` / PR #4 |

| # | File:line | Severity | Finding | Action | Fixed in commit |
|---|---|---|---|---|---|
| 1 | `StringFormatterServerTest.java:160` | Style | Story tests 1–16 depend on running in order | Accepted: this is deliberate (spec §10); all other tests use a fresh connection | n/a |

**Outcome:** Approved. 100 String Formatter tests; every status code in §3.3 is covered.

### Review R6: Final pre-submission review (whole codebase)

| Field | Value |
|---|---|
| Date | 16/12/2026 |
| Branch / PR | `main` / fix in PR #5 |

| # | File:line | Severity | Finding | Action | Fixed in commit |
|---|---|---|---|---|---|
| 1 | `StringFormatterServer.java` + 14 server classes | Minor | `mvn javadoc:javadoc` gave 77 warnings in our code: missing `@param`/`@throws` on the 12 command handlers, undocumented default constructors | Added the missing tags and documented constructors; now 0 warnings | `cb7584e` |

**Outcome:** Approved. `mvn clean test`: 102 tests, 0 failures.

## 4. Summary metrics (for presentation slide)

| Review | Major | Minor | Style | All resolved? |
|---|---|---|---|---|
| R1 | 0 | 0 | 1 | Yes (accepted) |
| R2 | 0 | 2 | 0 | Yes (UML updated) |
| R3 | 0 | 1 | 1 | Yes |
| R4 | 0 | 1 | 1 | Yes (accepted) |
| R5 | 0 | 0 | 1 | Yes (accepted) |
| R6 | 0 | 1 | 0 | Yes (fixed in `cb7584e`) |
| **Total** | **0** | **5** | **4** | **9/9** |
