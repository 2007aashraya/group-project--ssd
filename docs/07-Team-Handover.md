# Team Handover: What Each Role Builds Next

| | |
|---|---|
| **From** | Team Manager / System Architect |
| **Date** | 04/12/2026 |
| **Status** | Design complete (spec v1.0). Shared package and config files are in the project. |

The design is finished, so the other three roles can start. Read **`01-System-Design-Specification.md`** first; everything below points to sections in it. Don't change anything in the `App` or `shared` packages. If you think something in the design needs to change, message the architect so the spec gets updated for everyone.

## Already provided (by the Architect)

| What | Where |
|---|---|
| Design specification | `docs/01-System-Design-Specification.md` |
| UML diagrams, with sample code for the server loop and one handler | `docs/02-UML-Models.md` |
| UAT plan (25 tests) | `docs/03-User-Acceptance-Testing.md` |
| Coding standards + review checklist | `docs/04-Code-Quality-Reviews.md` |
| Project plan, Git workflow, risks | `docs/05-Project-Management-Plan.md` |
| `Command`, `StatusCode`, `Protocol`, `ConfigReader` | `src/main/java/StringFormatterApp/shared/` |
| `server.properties`, `client.properties` | project folder |
| UAT test file | `docs/uat-files/input.txt` |

---

## Server-Side Programmer (branch: `server`)

Package: `src/main/java/StringFormatterApp/server/`

| # | Task | Spec section |
|---|---|---|
| 1 | `StringFormatterException extends Exception`, with a `StatusCode` field and `getStatus()` | §3.3, UML §5 |
| 2 | `Formatter` interface, abstract `TextFormatter` and `IdentifierFormatter` | §5, UML §4 |
| 3 | `WordSplitter.split(text)`, checked against the table in §5.2 | §5.2 |
| 4 | The 11 formatter classes, checked against the tables in §5.1 and §5.3 | §5.1, §5.3 |
| 5 | `FormatterList` (a `HashMap` of all 11; `find(name)` throws `UNKNOWN_STYLE`; `getSortedNames()` uses `Collections.sort`) | UML §4 |
| 6 | `StyleDetector.detect(text)`, following the rules table in order | §5.4 |
| 7 | `ClientSession` with the fields in §4 (`Stack` for undo, `ArrayList` for history, `HashMap` for style counts) | §4, UML §5 |
| 8 | `StringFormatterServer extends Server`: `applyLogic` loop with a `switch`, plus one `handleX` method per command. Start from the sample code in UML §5 | §3, UML §5 |
| 9 | `ServerMain`: read `server.properties` with `ConfigReader`, then `new StringFormatterServer(maxText, maxHistory).start(port, false)` | §8 |
| 10 | Check the server gives exactly the replies in the §6 example | §6 |

**Must follow:** Rule 1 (read all parameters before checking anything) and Rule 2 (`new ClientSession` inside `applyLogic`), §3.4. Also follow the error check order in §3.3.

## Client-Side Programmer (branch: `client`)

Package: `src/main/java/StringFormatterApp/client/`

| # | Task | Spec section |
|---|---|---|
| 1 | `StringFormatterClient extends Client`: send HELLO on connect, then a loop that reads lines with `Scanner` and uses a `switch` on the first word | §7, UML §6 |
| 2 | Every command in the table in §7.2, sending exactly the messages listed | §7.2, §3.2 |
| 3 | `loadfile`: check the file exists, then `sendEnum(LOADFILE)` + `sendData(...)` | §7.2 |
| 4 | `save`: write the last result to a file with `FileWriter` | §7.2 |
| 5 | `ErrorPrinter`: `[ERROR 422] detail` + a hint, using `StatusCode.fromErrorMessage` / `getDetail` | §7.3 |
| 6 | `ClientMain`: read `client.properties` with `ConfigReader`, start the client, friendly message if the server is not running | §7.1, §8 |
| 7 | `Driver` in package `StringFormatterApp`: start the server (async) and one client, like `StarterApp.Driver` | §7.1 |

## Automated Test Engineer (branch: `testing`)

Folder: `src/test/java/StringFormatterApp/`

| # | Task | Spec section |
|---|---|---|
| 1 | `StringFormatterServerTest extends ServerTest`, with `startServer(new StringFormatterServer())` in `@BeforeAll` | §10 |
| 2 | Story test: the §6 example, step by step, using `@Order` | §6, §10 |
| 3 | One test for every error code in §3.3 (use a fresh connection for the 401 test) | §3.3, §10 |
| 4 | All 11 styles, using the example inputs and outputs in §5.1 and §5.3 | §5 |
| 5 | DETECT examples from §5.4 | §5.4 |
| 6 | Wrong-type tests (send `INT` instead of `STRING`) expecting `ProtocolViolationException` | §3.3, §10 |
| 7 | LOADFILE test: send a small byte array with `sendData(new ByteArrayInputStream(bytes), bytes.length)` | §3.2 |

You can start writing tests now, before the server is finished: the spec tells you every correct answer.

---

## How we work together

1. Each person works on their own branch (`server`, `client`, `testing`; the architect uses `documentation`).
2. Commit often with clear messages, e.g. `feat(server): add SnakeFormatter`. Marking looks at commit messages.
3. When something works, open a **Pull Request into `main`**. The architect reviews it with the checklist in `04-Code-Quality-Reviews.md` before merging.
4. After a merge, everyone pulls `main` into their own branch.
5. Key dates: **feature freeze Mon 4 Jan**, UAT 5–7 Jan, rehearsal Fri 8 Jan, presentation **w/c 11 Jan**.

## Still to do by the Architect (can only happen once code exists)

| Task | When | Where it's recorded |
|---|---|---|
| Review each Pull Request | as they arrive | `04-Code-Quality-Reviews.md` §3 + GitHub PR comments |
| Run UAT (2 runs) and log defects | 5–7 Jan | `03-User-Acceptance-Testing.md` |
| Update UML to match the final code | 5–8 Jan | `02-UML-Models.md` §8 |
| Fill in meeting log and progress tracker | weekly | `05-Project-Management-Plan.md` |
| Presentation slides | 7–8 Jan | `06-Presentation-Plan.md` |
