# Project Requirements & Completion Checklist

**Module:** Software Systems Development (CRN 12391) — Component 1: Development Team Project
**Application:** String Formatter
**Weighting:** 50% of module marks · **Suggested effort:** ~40 hours per student
**Submission / presentation:** w/c **11 January 2027** (in scheduled labs)
**Reassessment date (if needed):** 30 March 2027 (capped at 40%)

> This document lists **every requirement** from the assessment brief, plus the String Formatter
> features from the [System Design Specification](01-System-Design-Specification.md), and tracks whether each one is done.
> Maintained by the **Team Manager / System Architect**. Update the status and evidence columns
> whenever work is merged into `main`.

---

## Status key

| Symbol | Meaning |
|:------:|:--------|
| ⬜ | Not started |
| 🟡 | In progress, or designed but not built yet |
| ✅ | Done (evidence linked) |
| ➖ | Not applicable to this application |

**Owner key:** **R1** Team Manager / Architect · **R2** Server programmer · **R3** Client programmer · **R4** Test engineer · **ALL** every member

---

## Progress summary

| Section | Done | Total |
|:--------|:----:|:-----:|
| [A. General system requirements](#a-general-system-requirements-must) | 2 | 9 |
| [B. Role 1 — Team Manager / Architect](#b-role-1--team-manager--system-architect--designer) | 8 | 13 |
| [C. Role 2 — Server-side programmer](#c-role-2--server-side-programmer) | 0 | 8 |
| [D. Role 3 — Client-side programmer](#d-role-3--client-side-programmer) | 0 | 7 |
| [E. Role 4 — Automated test engineer](#e-role-4--automated-test-engineer) | 0 | 8 |
| [F. String Formatter features](#f-string-formatter--application-features) | 1 | 14 |
| [G. Good practice & learning outcomes](#g-good-practice--learning-outcomes) | 1 | 11 |
| [H. Version control](#h-version-control--team-workflow) | 2 | 7 |
| [I. Deliverables & submission](#i-deliverables--submission-each-member) | 0 | 6 |
| [J. Presentation](#j-final-team-presentation) | 0 | 7 |
| **Total** | **14** | **90** |

_Last updated: 16 Dec 2026_

---

## Team

Fill in the names and student IDs in the main [README](../README.md) as well.

| Role | Member | Contribution branch(es) |
|:-----|:-------|:------------------------|
| R1 — Team Manager / System Architect / Designer | _name_ | `documentation` |
| R2 — Server-side programmer | _name_ | `server` |
| R3 — Client-side programmer | _name_ | `client` |
| R4 — Automated test engineer | _name_ | `testing` |

A team has 4 members (5 only in exceptional cases; a 5th member builds a **second, independent client**).

---

## A. General system requirements (MUST)

From the brief: "All developed solutions MUST adhere to the following general principles."

| ID | Requirement | Owner | Status | Evidence / notes |
|:---|:------------|:-----:|:------:|:-----------------|
| A1 | Built in **Java** by **extending the SSD Comms Framework** (`App` package) | ALL | 🟡 | Framework on `main`; `StringFormatterApp.shared` written; server/client classes not yet |
| A2 | Multiple **independent components**: a **server** and at least one **client** | R2, R3 | ⬜ | Designed in spec §2 |
| A3 | **Balanced** division of responsibility between server and client | R1 | 🟡 | Designed in spec §2.3; check again once code exists |
| A4 | Components communicate **over a network** (sockets via `DataChannel`) | R2, R3 | ⬜ | |
| A5 | Server maintains **state** that affects how it responds to later requests | R2 | 🟡 | Designed: `ClientSession`, spec §4 |
| A6 | **Automated JUnit testing of the server** | R4 | ⬜ | Test plan in spec §10 |
| A7 | Good practice: inheritance hierarchies, encapsulation, JavaDoc, Java conventions, interfaces, collections | ALL | 🟡 | See section G |
| A8 | Based on a **common specification**: system design, communication protocol, data exchange formats | R1 | ✅ | [01-System-Design-Specification.md](01-System-Design-Specification.md) |
| A9 | Uses **version control**, which shows progress of development | ALL | ✅ | This repo |

---

## B. Role 1 — Team Manager / System Architect / Designer

| ID | Requirement from the brief | Status | Evidence / notes |
|:---|:------------|:------:|:-----------------|
| B1 | Oversee **management and monitoring** of the whole project | 🟡 | [05-Project-Management-Plan.md](05-Project-Management-Plan.md) (schedule, Git workflow, risks). Keep the meeting log and progress tracker up to date |
| B2 | **Design the overall system**: application logic and component architecture | ✅ | Spec §1, §2, §9 |
| B3 | Define the **communication protocol**: order and type of exchanged messages | ✅ | Spec §3.1, §3.2, §3.4, §4, §6 |
| B4 | Define and **document the message formats** (data exchange) | ✅ | Spec §3.2 + [`Command.java`](../src/main/java/StringFormatterApp/shared/Command.java) |
| B5 | Define **error and protocol-violation responses** | ✅ | Spec §3.3 + [`StatusCode.java`](../src/main/java/StringFormatterApp/shared/StatusCode.java) |
| B6 | Design the client **command-line input mechanism** | ✅ | Spec §7 |
| B7 | Produce **UML class models** that match the **final implementation** | 🟡 | [02-UML-Models.md](02-UML-Models.md) (design done). Update to the final code using the checklist in §8 |
| B8 | UML **sequence and state diagrams** for the main exchanges (extra) | ✅ | UML §7, spec §4 |
| B9 | **Support component integration** and testing | 🟡 | Shared package, [07-Team-Handover.md](07-Team-Handover.md), spec §10. Merging PRs still to come |
| B10 | Perform and **document code quality reviews** | 🟡 | Standards and checklist ready in [04-Code-Quality-Reviews.md](04-Code-Quality-Reviews.md). Reviews R1–R6 still to do |
| B11 | **Design** User Acceptance Tests (UAT) | ✅ | [03-User-Acceptance-Testing.md](03-User-Acceptance-Testing.md): 8 user stories, 25 tests |
| B12 | **Document and apply** UAT, recording results | ⬜ | Run 5–7 Jan; fill in the Actual/Result columns |
| B13 | Design **file formats** | ✅ | Spec §8 + `server.properties`, `client.properties`, [`ConfigReader.java`](../src/main/java/StringFormatterApp/shared/ConfigReader.java) |

### What the architect still has to do

These can only happen once the others have written code:

1. Review each Pull Request with the checklist in [04-Code-Quality-Reviews.md](04-Code-Quality-Reviews.md) and record it in the review log (B10).
2. Run UAT twice and fill in the results (B12).
3. Update the UML to match the final code (B7).
4. Keep the meeting log and progress tracker in [05-Project-Management-Plan.md](05-Project-Management-Plan.md) up to date (B1).
5. Prepare your 5-minute slides from [06-Presentation-Plan.md](06-Presentation-Plan.md).

---

## C. Role 2 — Server-side programmer

The core tasks must be written by the developer (third-party libraries may only be used for app-specific logic). Task list: [07-Team-Handover.md](07-Team-Handover.md).

| ID | Requirement | Status | Evidence / notes |
|:---|:------------|:------:|:-----------------|
| C1 | `StringFormatterServer` **extends `App.Server`** and overrides `applyLogic(DataChannel)` | ⬜ | |
| C2 | **Await the initial connection**, then receive subsequent requests from clients | ⬜ | |
| C3 | **Interpret the instruction and payload** of each request | ⬜ | Spec §3.2 |
| C4 | **Perform the appropriate action** for each request (formatting logic) | ⬜ | Spec §5 |
| C5 | **Send responses** with operation results | ⬜ | |
| C6 | Report **error conditions** and **protocol violations** to the client | ⬜ | Spec §3.3 |
| C7 | **Maintain state** and apply the correct logic based on the **order of instructions** | ⬜ | Spec §4 |
| C8 | Provide **persistent storage** (if applicable) | ➖ | Not in scope (spec §1) |

---

## D. Role 3 — Client-side programmer

| ID | Requirement | Status | Evidence / notes |
|:---|:------------|:------:|:-----------------|
| D1 | `StringFormatterClient` **extends `App.Client`** and overrides `applyLogic(DataChannel)` | ⬜ | |
| D2 | **Connect to the server** using configuration data (IP address / port) | ⬜ | `client.properties`, spec §7.1 |
| D3 | **Take user input**, then parse and interpret it before sending it in the agreed format | ⬜ | Spec §7.2 |
| D4 | **Send payload data** (a text file) along with instructions | ⬜ | `loadfile`, spec §7.2 |
| D5 | **Receive and interpret responses**, and report them to the user (screen or file) | ⬜ | `save`, spec §7.2 |
| D6 | Handle **error conditions** reported by the server and **protocol violations** | ⬜ | Spec §7.3 |
| D7 | _(5-person team only)_ A **second, independent client** | ➖ | 4-person team |

---

## E. Role 4 — Automated test engineer

Most tests should go through the server's **public protocol**, acting as a **dummy client** (extend `App.ServerTest`). Test plan: spec §10.

| ID | Requirement | Status | Evidence / notes |
|:---|:------------|:------:|:-----------------|
| E1 | `StringFormatterServerTest` **extends `App.ServerTest`** and starts the real server | ⬜ | |
| E2 | Server **follows the protocol** defined by the architect (spec §6 story test) | ⬜ | |
| E3 | Server **correctly interprets instructions and payloads** (including `LOADFILE` data) | ⬜ | |
| E4 | Server **implements the application logic** correctly (all 11 styles + DETECT) | ⬜ | Spec §5 tables |
| E5 | Server **gracefully handles invalid requests** | ⬜ | |
| E6 | Server **reports application errors** to the client (every code in spec §3.3) | ⬜ | |
| E7 | Server **reports protocol violations** (wrong message type) | ⬜ | |
| E8 | **State-dependent behaviour** tested (HELLO first, UNDO with nothing to undo, buffer) | ⬜ | |

---

## F. String Formatter — application features

From the brief: _"String Formatter (change all letters to capital, snake_case, camelCase etc.)"_. The full list comes from the spec.

| ID | Feature | Owner | Status | Spec |
|:---|:--------|:-----:|:------:|:-----|
| F1 | **UPPER**, **SNAKE** (snake_case), **CAMEL** (camelCase): the styles named in the brief | R2 | ⬜ | §5.1, §5.3 |
| F2 | The other 8 styles: LOWER, TITLE, SENTENCE, TOGGLE, PASCAL, CONSTANT, KEBAB, DOT | R2 | ⬜ | §5.1, §5.3 |
| F3 | `WordSplitter`: splits text into words for the 6 identifier styles | R2 | ⬜ | §5.2 |
| F4 | `DETECT`: works out which style some text is in | R2 | ⬜ | §5.4 |
| F5 | `STYLES`: list of all styles, sorted A–Z | R2 | ⬜ | §3.2 |
| F6 | `HELLO` / `BYE`: start and end a session (HELLO must come first) | R2 | ⬜ | §3.2, §4 |
| F7 | Buffer: `LOAD`, `LOADFILE`, `APPLY`, `SHOW` | R2 | ⬜ | §3.2 |
| F8 | `UNDO` using a `Stack` (max 20) | R2 | ⬜ | §3.2, §4 |
| F9 | `HISTORY` and `STATS` | R2 | ⬜ | §3.2 |
| F10 | All 9 error codes (400–500), sent with `StatusCode` | R2 | ⬜ | §3.3 |
| F11 | Client commands, including `help`, `save` and usage lines | R3 | ⬜ | §7.2 |
| F12 | Config file formats and files written | R1 | ✅ | §8, `server.properties`, `client.properties` |
| F13 | `ServerMain` / `ClientMain` read the config files with `ConfigReader` | R2, R3 | ⬜ | §8 |
| F14 | `Driver` starts the server and a client together for demos | R3 | ⬜ | §7.1 |

---

## G. Good practice & learning outcomes

How the design meets these is explained in spec §11. 🟡 = designed but not coded yet.

| ID | Requirement | Owner | Status | Evidence / notes |
|:---|:------------|:-----:|:------:|:-----------------|
| G1 | **LO1** Abstraction: `Formatter` **interface** | R1, R2 | 🟡 | UML §4 |
| G2 | **LO1** **Inheritance hierarchy**: `TextFormatter` / `IdentifierFormatter` → 11 classes; framework subclasses | ALL | 🟡 | UML §4 |
| G3 | **LO1** **Exception handling**: `StringFormatterException` with a `StatusCode`; server never crashes | R2 | 🟡 | Spec §3.3, UML §5 |
| G4 | **LO1** **Reusable components**: `shared` package used by server, client and tests | R1 | ✅ | `src/main/java/StringFormatterApp/shared` |
| G5 | **Encapsulation**: private fields, getters only where needed | ALL | 🟡 | Shared package follows it |
| G6 | **JavaDoc** on every public class and method | ALL | 🟡 | Shared package done |
| G7 | **Java naming conventions** and consistent formatting | ALL | 🟡 | Checked in code reviews (B10) |
| G8 | **LO2** **Collections**: `ArrayList`, `Stack`, `HashMap` | R2 | 🟡 | Spec §4 |
| G9 | **LO2** Searching / sorting (`Collections.sort` for STYLES, `HashMap` lookup by name) | R2 | 🟡 | Spec §11 |
| G10 | **LO2** **Algorithm efficiency** (one pass to split words, O(1) lookup) | R2 | 🟡 | Spec §11 |
| G11 | **LO3** Team roles understood and applied | ALL | 🟡 | RACI table, spec §12 |

---

## H. Version control & team workflow

| ID | Requirement | Owner | Status | Evidence / notes |
|:---|:------------|:-----:|:------:|:-----------------|
| H1 | Single **shared team repository** | R1 | ✅ | This repo |
| H2 | Starter framework committed to `main` | R1 | ✅ | First commit on `main` |
| H3 | Role branches created: `server`, `client`, `testing`, `documentation` | R1 | 🟡 | `documentation` created; the others create theirs from `main` |
| H4 | **Meaningful commit messages** on each person's branch (examined at marking) | ALL | 🟡 | Format in [04-Code-Quality-Reviews.md](04-Code-Quality-Reviews.md) §1 |
| H5 | Branches **merged into `main` regularly** through reviewed Pull Requests | R1 | ⬜ | |
| H6 | README **team table** completed (names, IDs, roles, branches) | R1 | 🟡 | Roles and branches filled; names and IDs missing |
| H7 | README **sources table** completed (tutorials, references, AI tools used) | ALL | 🟡 | Architect's sources added; others add theirs |

---

## I. Deliverables & submission (each member)

| ID | Requirement | Owner | Status | Evidence / notes |
|:---|:------------|:-----:|:------:|:-----------------|
| I1 | **Zip** of all artefacts you personally produced uploaded to **MyBeckett** | ALL | ⬜ | Architect: `docs/`, `shared/` package, config files |
| I2 | **Version-control branches** you contributed to, identified | ALL | ⬜ | Listed in README team table |
| I3 | **Link to the GitHub repository** submitted on MyBeckett | ALL | ⬜ | |
| I4 | **Your own presentation slides** uploaded to MyBeckett | ALL | ⬜ | |
| I5 | Work of others **fully acknowledged and referenced** | ALL | ⬜ | Sources table |
| I6 | The application chosen is **registered on MyBeckett** (one team per application) | R1 | ⬜ | Confirm String Formatter is reserved for us |

---

## J. Final team presentation

The presentation is the **main way the work is assessed**. It is a technical walkthrough of how the system was built, not just a product demo. Architect's plan: [06-Presentation-Plan.md](06-Presentation-Plan.md).

| ID | Requirement | Owner | Status | Evidence / notes |
|:---|:------------|:-----:|:------:|:-----------------|
| J1 | Team presentation of about **20 minutes** in total | ALL | ⬜ | |
| J2 | Each member presents **about 5 minutes** on **their own contribution only** | ALL | ⬜ | |
| J3 | Slides show **all artefacts**: designs, source code, documentation | ALL | ⬜ | |
| J4 | Shows **how** the system was built (mechanism), not just a demo | ALL | ⬜ | |
| J5 | Commit history / branches shown as evidence | ALL | ⬜ | |
| J6 | Rehearsed for **timing** (5 minutes each) | ALL | ⬜ | |
| J7 | **Every member attends**: absence without mitigation = Non-Submission | ALL | ⬜ | |

---

## Marking criteria (25% each, graded per student)

Use this as a self-check before the presentation.

| Criterion | What earns the top band (>80%) | Self-check |
|:----------|:-------------------------------|:----------:|
| **Significance and size of contribution** | A significant contribution of very high quality work | ⬜ |
| **Integration with other components and team artefacts** | Your work integrates perfectly with all other parts of the product | ⬜ |
| **Application of good practice for your role** | All aspects of good practice applied to an impeccable standard | ⬜ |
| **Presentation** (timing, clarity, accuracy, evidence, coverage) | Fully accurate and delivered to an exceptional standard | ⬜ |
