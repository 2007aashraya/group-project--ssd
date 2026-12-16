# Project Requirements & Completion Checklist

**Module:** Software Systems Development (CRN 12391) — Component 1: Development Team Project
**Application:** String Formatter
**Weighting:** 50% of module marks · **Suggested effort:** ~40 hours per student
**Submission / presentation:** w/c **11 January 2027** (in scheduled labs)
**Reassessment date (if needed):** 30 March 2027 (capped at 40%)

> This document lists **every requirement** from the assessment brief, plus the String Formatter
> features from the [System Design Specification](01-System-Design-Specification.md), and tracks whether each one is done.
> Maintained by the **Team Manager / System Architect**.

---

## Status key

| Symbol | Meaning |
|:------:|:--------|
| ⬜ | Not started |
| 🟡 | In progress |
| ✅ | Done (evidence linked) |
| ➖ | Not applicable to this application (counted as done) |

**Owner key:** **R1** Team Manager / Architect · **R2** Server programmer · **R3** Client programmer · **R4** Test engineer · **ALL** every member

---

## Progress summary

| Section | Done | Total |
|:--------|:----:|:-----:|
| [A. General system requirements](#a-general-system-requirements-must) | 9 | 9 |
| [B. Role 1 — Team Manager / Architect](#b-role-1--team-manager--system-architect--designer) | 12 | 13 |
| [C. Role 2 — Server-side programmer](#c-role-2--server-side-programmer) | 8 | 8 |
| [D. Role 3 — Client-side programmer](#d-role-3--client-side-programmer) | 7 | 7 |
| [E. Role 4 — Automated test engineer](#e-role-4--automated-test-engineer) | 8 | 8 |
| [F. String Formatter features](#f-string-formatter--application-features) | 14 | 14 |
| [G. Good practice & learning outcomes](#g-good-practice--learning-outcomes) | 10 | 11 |
| [H. Version control](#h-version-control--team-workflow) | 7 | 7 |
| [I. Deliverables & submission](#i-deliverables--submission-each-member) | 2 | 6 |
| [J. Presentation](#j-final-team-presentation) | 3 | 7 |
| **Total** | **80** | **90** |

**The software is finished.** The team table and slides are done. What's left: the team name, the meeting log, MyBeckett registration and uploads, and giving the presentation in January.

_Last updated: 16 Dec 2026 · `main` passes `mvn clean test` (102 tests, 0 failures) · UAT run 1: 25/25_

---

## Team

Fill in the names and student IDs in the main [README](../README.md) as well.

| Role | Member | Contribution branch(es) |
|:-----|:-------|:------------------------|
| R1 — Team Manager / System Architect / Designer | Nabin Basnet (c7682975) | `documentation` |
| R2 — Server-side programmer | Aashraya Gyawali (c7682987) | `server` |
| R3 — Client-side programmer | Brabim Poudel (c7683997) | `client` |
| R4 — Automated test engineer | Pema Phuntsok Tamang (c7684019) | `testing` |

---

## A. General system requirements (MUST)

From the brief: "All developed solutions MUST adhere to the following general principles."

| ID | Requirement | Owner | Status | Evidence |
|:---|:------------|:-----:|:------:|:---------|
| A1 | Built in **Java** by **extending the SSD Comms Framework** (`App` package) | ALL | ✅ | `StringFormatterServer extends Server`, `StringFormatterClient extends Client`, `StringFormatterServerTest extends ServerTest` |
| A2 | Multiple **independent components**: a **server** and at least one **client** | R2, R3 | ✅ | `ServerMain` and `ClientMain` run as separate programs (UAT run 1) |
| A3 | **Balanced** division of responsibility between server and client | R1 | ✅ | Spec §2.3: server converts, detects and keeps sessions; client parses input, sends/saves files, shows results and errors |
| A4 | Components communicate **over a network** (sockets via `DataChannel`) | R2, R3 | ✅ | Port 2048, set in `server.properties` / `client.properties` |
| A5 | Server maintains **state** that affects how it responds to later requests | R2 | ✅ | `ClientSession`: HELLO first, buffer, undo, history, stats (UAT-11–13, 20–21) |
| A6 | **Automated JUnit testing of the server** | R4 | ✅ | `src/test/java/StringFormatterApp`: 100 tests, all passing |
| A7 | Good practice: inheritance hierarchies, encapsulation, JavaDoc, Java conventions, interfaces, collections | ALL | ✅ | See section G; reviews R1–R6 |
| A8 | Based on a **common specification**: system design, communication protocol, data exchange formats | R1 | ✅ | [01-System-Design-Specification.md](01-System-Design-Specification.md) |
| A9 | Uses **version control**, which shows progress of development | ALL | ✅ | Role branches + PRs #1–#5 |

---

## B. Role 1 — Team Manager / System Architect / Designer

| ID | Requirement from the brief | Status | Evidence |
|:---|:------------|:------:|:---------|
| B1 | Oversee **management and monitoring** of the whole project | 🟡 | [05-Project-Management-Plan.md](05-Project-Management-Plan.md): schedule, Git workflow, risks and progress tracker done. **Meeting log still empty**: fill it in with your real team meetings |
| B2 | **Design the overall system**: application logic and component architecture | ✅ | Spec §1, §2, §9 |
| B3 | Define the **communication protocol**: order and type of exchanged messages | ✅ | Spec §3.1, §3.2, §3.4, §4, §6 |
| B4 | Define and **document the message formats** (data exchange) | ✅ | Spec §3.2 + [`Command.java`](../src/main/java/StringFormatterApp/shared/Command.java) |
| B5 | Define **error and protocol-violation responses** | ✅ | Spec §3.3 + [`StatusCode.java`](../src/main/java/StringFormatterApp/shared/StatusCode.java) |
| B6 | Design the client **command-line input mechanism** | ✅ | Spec §7 |
| B7 | Produce **UML class models** that match the **final implementation** | ✅ | [02-UML-Models.md](02-UML-Models.md) v1.1, checked against the code (§8) |
| B8 | UML **sequence and state diagrams** for the main exchanges (extra) | ✅ | UML §7, spec §4 |
| B9 | **Support component integration** and testing | ✅ | Shared package, [07-Team-Handover.md](07-Team-Handover.md), PRs #1–#5 merged into `main` |
| B10 | Perform and **document code quality reviews** | ✅ | [04-Code-Quality-Reviews.md](04-Code-Quality-Reviews.md): reviews R1–R6, 9 findings, all resolved |
| B11 | **Design** User Acceptance Tests (UAT) | ✅ | [03-User-Acceptance-Testing.md](03-User-Acceptance-Testing.md): 8 user stories, 25 tests |
| B12 | **Document and apply** UAT, recording results | ✅ | UAT run 1: 25/25 passed, 1 low defect logged (D-01) |
| B13 | Design **file formats** | ✅ | Spec §8 + `server.properties`, `client.properties`, [`ConfigReader.java`](../src/main/java/StringFormatterApp/shared/ConfigReader.java) |

---

## C. Role 2 — Server-side programmer

| ID | Requirement | Status | Evidence |
|:---|:------------|:------:|:---------|
| C1 | `StringFormatterServer` **extends `App.Server`** and overrides `applyLogic(DataChannel)` | ✅ | `server/StringFormatterServer.java` |
| C2 | **Await the initial connection**, then receive subsequent requests from clients | ✅ | Loop in `applyLogic`; `ServerMain` starts the server |
| C3 | **Interpret the instruction and payload** of each request | ✅ | `receiveEnum(Command.class)` then one `handleX` method per command |
| C4 | **Perform the appropriate action** for each request | ✅ | 11 formatters, `StyleDetector`, `ClientSession` |
| C5 | **Send responses** with operation results | ✅ | Replies exactly as spec §3.2 (§6 story test passes) |
| C6 | Report **error conditions** and **protocol violations** to the client | ✅ | `StringFormatterException` + `StatusCode` (all 9 codes tested) |
| C7 | **Maintain state** and apply the correct logic based on the **order of instructions** | ✅ | `ClientSession`, one per client (Rule 2) |
| C8 | Provide **persistent storage** (if applicable) | ➖ | Not in scope (spec §1) |

---

## D. Role 3 — Client-side programmer

| ID | Requirement | Status | Evidence |
|:---|:------------|:------:|:---------|
| D1 | `StringFormatterClient` **extends `App.Client`** and overrides `applyLogic(DataChannel)` | ✅ | `client/StringFormatterClient.java` |
| D2 | **Connect to the server** using configuration data (IP address / port) | ✅ | `ClientMain` reads `client.properties` (UAT-01, UAT-02) |
| D3 | **Take user input**, then parse and interpret it before sending it in the agreed format | ✅ | `runCommand` + usage lines (UAT-17, UAT-19) |
| D4 | **Send payload data** (a text file) along with instructions | ✅ | `loadfile` → `sendData` (UAT-14) |
| D5 | **Receive and interpret responses**, and report them to the user (screen or file) | ✅ | Results on screen; `save` writes to a file (UAT-14) |
| D6 | Handle **error conditions** reported by the server and **protocol violations** | ✅ | `ErrorPrinter` (UAT-12, 16, 18) |
| D7 | _(5-person team only)_ A **second, independent client** | ➖ | 4-person team |

---

## E. Role 4 — Automated test engineer

| ID | Requirement | Status | Evidence |
|:---|:------------|:------:|:---------|
| E1 | `StringFormatterServerTest` **extends `App.ServerTest`** and starts the real server | ✅ | `@BeforeAll startServer(new StringFormatterServer())` |
| E2 | Server **follows the protocol** defined by the architect | ✅ | Spec §6 story, steps 1–16 |
| E3 | Server **correctly interprets instructions and payloads** (including `LOADFILE` data) | ✅ | `loadFileReturnsCharacterCountAndShowReturnsText`, `loadFileThenApplyUpperKeepsLineBreaks` |
| E4 | Server **implements the application logic** correctly (all 11 styles + DETECT) | ✅ | `FormatterTest`: 54 tests, every example row in spec §5 |
| E5 | Server **gracefully handles invalid requests** | ✅ | 400/413/422/424 tests; server keeps running |
| E6 | Server **reports application errors** to the client | ✅ | Every code in spec §3.3 covered |
| E7 | Server **reports protocol violations** (wrong message type) | ✅ | `wrongMessageTypeIsProtocolViolationAndServerCarriesOn`, `wrongParameterTypeIs…` |
| E8 | **State-dependent behaviour** tested | ✅ | HELLO-first (401), 403, 409, 410, history/undo caps, independent sessions |

---

## F. String Formatter — application features

| ID | Feature | Owner | Status | Evidence |
|:---|:--------|:-----:|:------:|:---------|
| F1 | **UPPER**, **SNAKE**, **CAMEL**: the styles named in the brief | R2 | ✅ | UAT-03, 04, 14 |
| F2 | The other 8 styles: LOWER, TITLE, SENTENCE, TOGGLE, PASCAL, CONSTANT, KEBAB, DOT | R2 | ✅ | `FormatterTest`, UAT-05–08 |
| F3 | `WordSplitter` | R2 | ✅ | 8 split tests |
| F4 | `DETECT` | R2 | ✅ | 17 detect tests, UAT-09–10 |
| F5 | `STYLES`, sorted A–Z | R2 | ✅ | UAT-22 |
| F6 | `HELLO` / `BYE` | R2 | ✅ | UAT-01, 25 |
| F7 | Buffer: `LOAD`, `LOADFILE`, `APPLY`, `SHOW` | R2 | ✅ | UAT-11, 14 |
| F8 | `UNDO` using a `Stack` (max 20) | R2 | ✅ | UAT-11, 13; `undoListKeepsOnly20Items` |
| F9 | `HISTORY` and `STATS` | R2 | ✅ | UAT-20–21 |
| F10 | All 9 error codes (400–500) | R2 | ✅ | Server tests |
| F11 | Client commands, including `help`, `save` and usage lines | R3 | ✅ | UAT-14, 17, 19, 23 |
| F12 | Config file formats and files | R1 | ✅ | `server.properties`, `client.properties` |
| F13 | `ServerMain` / `ClientMain` read the config files | R2, R3 | ✅ | UAT-01 (name `alice` read from the file) |
| F14 | `Driver` starts the server and a client together | R3 | ✅ | `StringFormatterApp.Driver` |

---

## G. Good practice & learning outcomes

| ID | Requirement | Owner | Status | Evidence |
|:---|:------------|:-----:|:------:|:---------|
| G1 | **LO1** Abstraction: `Formatter` **interface** | R1, R2 | ✅ | `server/Formatter.java` |
| G2 | **LO1** **Inheritance hierarchy** | ALL | ✅ | `Formatter` → `TextFormatter`/`IdentifierFormatter` → 11 classes; framework subclasses |
| G3 | **LO1** **Exception handling** | R2 | ✅ | `StringFormatterException` with a `StatusCode`; server never crashes (UAT) |
| G4 | **LO1** **Reusable components** | R1 | ✅ | `shared` package used by server, client and tests; `WordSplitter` shared by 6 styles |
| G5 | **Encapsulation** | ALL | ✅ | All fields `private`; checked in reviews |
| G6 | **JavaDoc** on every public class and method | ALL | ✅ | `mvn javadoc:javadoc`: 0 warnings in our code (review R6) |
| G7 | **Java naming conventions** | ALL | ✅ | Reviews R1–R6 |
| G8 | **LO2** **Collections**: `ArrayList`, `Stack`, `HashMap` | R2 | ✅ | `ClientSession`, `FormatterList` |
| G9 | **LO2** Searching / sorting | R2 | ✅ | `Collections.sort` for STYLES; `HashMap` lookup by name |
| G10 | **LO2** **Algorithm efficiency** | R2 | ✅ | One pass to split words; O(1) style lookup |
| G11 | **LO3** Team roles understood and applied | ALL | 🟡 | RACI in spec §12; shown when each member presents their role |

---

## H. Version control & team workflow

| ID | Requirement | Owner | Status | Evidence |
|:---|:------------|:-----:|:------:|:---------|
| H1 | Single **shared team repository** | R1 | ✅ | This repo |
| H2 | Starter framework committed to `main` | R1 | ✅ | First commit on `main` |
| H3 | Role branches: `server`, `client`, `testing`, `documentation` | R1 | ✅ | All four exist |
| H4 | **Meaningful commit messages** | ALL | ✅ | `type(scope): summary` format on every branch |
| H5 | Branches **merged into `main`** through reviewed Pull Requests | R1 | ✅ | PRs #1–#5 |
| H6 | README **team table** completed (names, IDs, roles, branches) | R1 | ✅ | Names, IDs, roles and branches filled (team name still to choose) |
| H7 | README **sources table** completed, including AI tools | ALL | ✅ | README sources table |

---

## I. Deliverables & submission (each member)

| ID | Requirement | Owner | Status | Evidence / notes |
|:---|:------------|:-----:|:------:|:-----------------|
| I1 | **Zip** of all artefacts you personally produced uploaded to **MyBeckett** | ALL | ⬜ | Due w/c 11 Jan |
| I2 | **Version-control branches** you contributed to, identified | ALL | ✅ | README team table: each member and their branch |
| I3 | **Link to the GitHub repository** submitted on MyBeckett | ALL | ⬜ | |
| I4 | **Your own presentation slides** uploaded to MyBeckett | ALL | 🟡 | Slides ready in [presentations/](presentations/), one deck per role, with speaker notes. Upload to MyBeckett |
| I5 | Work of others **fully acknowledged and referenced** | ALL | ✅ | README sources table |
| I6 | The application is **registered on MyBeckett** (one team per application) | R1 | ⬜ | Confirm String Formatter is reserved for us |

---

## J. Final team presentation

| ID | Requirement | Owner | Status | Notes |
|:---|:------------|:-----:|:------:|:------|
| J1 | Team presentation of about **20 minutes** in total | ALL | ⬜ | |
| J2 | Each member presents **about 5 minutes** on **their own contribution only** | ALL | 🟡 | Each deck is 6–7 slides about that member's own role. Practise to 5 minutes |
| J3 | Slides show **all artefacts**: designs, source code, documentation | ALL | ✅ | Decks show the design, UML, real code, tests and docs |
| J4 | Shows **how** the system was built, not just a demo | ALL | ✅ | Code walk-throughs (main loop, handlers, parsing, tests) |
| J5 | Commit history / branches shown as evidence | ALL | ✅ | Branch and PR slide plus each member's commit list. Live: `git log --graph --all` or GitHub Insights → Network |
| J6 | Rehearsed for **timing** (5 minutes each) | ALL | ⬜ | Plan: Fri 8 Jan |
| J7 | **Every member attends**: absence without mitigation = Non-Submission | ALL | ⬜ | |

---

## Marking criteria (25% each, graded per student)

| Criterion | What earns the top band (>80%) | Self-check |
|:----------|:-------------------------------|:----------:|
| **Significance and size of contribution** | A significant contribution of very high quality work | ⬜ |
| **Integration with other components and team artefacts** | Your work integrates perfectly with all other parts of the product | ⬜ |
| **Application of good practice for your role** | All aspects of good practice applied to an impeccable standard | ⬜ |
| **Presentation** (timing, clarity, accuracy, evidence, coverage) | Fully accurate and delivered to an exceptional standard | ⬜ |
