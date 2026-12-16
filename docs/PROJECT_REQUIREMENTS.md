# Project Requirements & Completion Checklist

**Module:** Software Systems Development (CRN 12391) — Component 1: Development Team Project
**Application:** String Formatter
**Weighting:** 50% of module marks · **Suggested effort:** ~40 hours per student
**Submission / presentation:** w/c **11 January 2027** (in scheduled labs)
**Reassessment date (if needed):** 30 March 2027 (capped at 40%)

> This document lists **every requirement** from the assessment brief, plus the String Formatter
> features the team has agreed to build, and tracks whether each one is done.
> Maintained by the **Team Manager / System Architect**. Update the status and evidence columns
> whenever work is merged into `main`.

---

## Status key

| Symbol | Meaning |
|:------:|:--------|
| ⬜ | Not started |
| 🟡 | In progress |
| ✅ | Done (evidence linked) |
| ➖ | Not applicable to this application |

**Owner key:** **R1** Team Manager / Architect · **R2** Server programmer · **R3** Client programmer · **R4** Test engineer · **ALL** every member

---

## Progress summary

| Section | Done | Total |
|:--------|:----:|:-----:|
| [A. General system requirements](#a-general-system-requirements-must) | 1 | 9 |
| [B. Role 1 — Team Manager / Architect](#b-role-1--team-manager--system-architect--designer) | 0 | 13 |
| [C. Role 2 — Server-side programmer](#c-role-2--server-side-programmer) | 0 | 8 |
| [D. Role 3 — Client-side programmer](#d-role-3--client-side-programmer) | 0 | 7 |
| [E. Role 4 — Automated test engineer](#e-role-4--automated-test-engineer) | 0 | 8 |
| [F. String Formatter features](#f-string-formatter--application-features) | 0 | 14 |
| [G. Good practice & learning outcomes](#g-good-practice--learning-outcomes) | 0 | 11 |
| [H. Version control](#h-version-control--team-workflow) | 2 | 7 |
| [I. Deliverables & submission](#i-deliverables--submission-each-member) | 0 | 6 |
| [J. Presentation](#j-final-team-presentation) | 0 | 7 |
| **Total** | **3** | **90** |

_Last updated: 16 Dec 2026_

---

## Team

Fill in the team table in the main [README](../README.md) as well.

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
| A1 | Built in **Java** by **extending the SSD Comms Framework** (`App` package) | ALL | 🟡 | Framework imported to `main`; app classes not written yet |
| A2 | Multiple **independent components**: a **server** and at least one **client** | R2, R3 | ⬜ | |
| A3 | **Balanced** division of responsibility between server and client | R1 | ⬜ | Server formats text; client handles input parsing, file payloads, output rendering |
| A4 | Components communicate **over a network** (sockets via `DataChannel`) | R2, R3 | ⬜ | |
| A5 | Server maintains **state** that affects how it responds to later requests | R2 | ⬜ | See F11–F13 |
| A6 | **Automated JUnit testing of the server** | R4 | ⬜ | |
| A7 | Good practice: inheritance hierarchies, encapsulation, JavaDoc, Java conventions, interfaces, collections | ALL | ⬜ | See section G |
| A8 | Based on a **common specification**: system design, communication protocol, data exchange formats | R1 | ⬜ | See B2–B5 |
| A9 | Uses **version control**, which shows progress of development | ALL | ✅ | This repo |

---

## B. Role 1 — Team Manager / System Architect / Designer

| ID | Requirement | Status | Evidence / notes |
|:---|:------------|:------:|:-----------------|
| B1 | Oversee **management and monitoring** of the whole project (task plan, meeting notes, progress tracking) | 🟡 | This checklist |
| B2 | **Design the overall system**: application logic and component architecture | ⬜ | `docs/design/architecture.md` |
| B3 | Define the **communication protocol**: order and type of exchanged messages | ⬜ | `docs/protocol/PROTOCOL.md` |
| B4 | Define and **document the message formats** (data exchange) | ⬜ | `docs/protocol/PROTOCOL.md` |
| B5 | Define **error and protocol-violation responses** (error messages the server sends) | ⬜ | `docs/protocol/PROTOCOL.md` |
| B6 | Design the client **command-line input mechanism** (menu / command syntax) or GUI | ⬜ | `docs/design/client-ui.md` |
| B7 | Produce **UML class models** that match the **final implementation** | ⬜ | `docs/uml/` (update after final merge) |
| B8 | UML **sequence diagrams** for the main message exchanges (recommended) | ⬜ | `docs/uml/` |
| B9 | **Support component integration** and testing (merges, integration runs) | ⬜ | Pull requests / merge commits |
| B10 | Perform and **document code quality reviews**: code and comment quality, conventions | ⬜ | `docs/reviews/` (one record per review) |
| B11 | **Design** User Acceptance Tests (UAT) | ⬜ | `docs/testing/UAT.md` |
| B12 | **Document and apply** UAT, recording results | ⬜ | `docs/testing/UAT-results.md` |
| B13 | Design database schema / queries or **file formats** (if applicable) | ⬜ | Batch-file input and history export format, if used |

---

## C. Role 2 — Server-side programmer

The core tasks must be written by the developer (third-party libraries may only be used for app-specific logic).

| ID | Requirement | Status | Evidence / notes |
|:---|:------------|:------:|:-----------------|
| C1 | Server class **extends `App.Server`** and overrides `applyLogic(DataChannel)` | ⬜ | |
| C2 | **Await the initial connection**, then receive subsequent requests from clients | ⬜ | |
| C3 | **Interpret the instruction and payload** of each request | ⬜ | |
| C4 | **Perform the appropriate action** for each request (formatting logic) | ⬜ | |
| C5 | **Send responses** with operation results | ⬜ | |
| C6 | Report **error conditions** and **protocol violations** to the client (`sendErrorMessage`) | ⬜ | |
| C7 | **Maintain state** and apply the correct logic based on the **order of instructions** | ⬜ | |
| C8 | Provide **persistent storage** (if applicable, e.g. saved history or preferences) | ⬜ | Optional, decide in design |

---

## D. Role 3 — Client-side programmer

| ID | Requirement | Status | Evidence / notes |
|:---|:------------|:------:|:-----------------|
| D1 | Client class **extends `App.Client`** and overrides `applyLogic(DataChannel)` | ⬜ | |
| D2 | **Connect to the server** using configuration data (IP address / port) | ⬜ | |
| D3 | **Take user input**, then parse and interpret it before sending it in the agreed format | ⬜ | |
| D4 | **Send payload data** (e.g. a text file) along with instructions | ⬜ | Uses `sendData` |
| D5 | **Receive and interpret responses**, and report them to the user (plain text, HTML, file etc.) | ⬜ | |
| D6 | Handle **error conditions** reported by the server and **protocol violations** | ⬜ | Catch `ErrorReportException` / `ProtocolViolationException` |
| D7 | _(5-person team only)_ A **second, independent client** with a different interaction style | ➖ | e.g. batch file in, HTML out |

---

## E. Role 4 — Automated test engineer

Most tests should go through the server's **public protocol**, acting as a **dummy client** (extend `App.ServerTest`).

| ID | Requirement | Status | Evidence / notes |
|:---|:------------|:------:|:-----------------|
| E1 | Test class(es) **extend `App.ServerTest`** and start the real server | ⬜ | |
| E2 | Server **follows the protocol** defined by the architect | ⬜ | |
| E3 | Server **correctly interprets instructions and payloads** in the agreed formats | ⬜ | |
| E4 | Server **implements the application logic** correctly (one test per format type) | ⬜ | |
| E5 | Server **gracefully handles invalid requests** | ⬜ | |
| E6 | Server **reports application errors** to the client | ⬜ | |
| E7 | Server **reports protocol violations** (wrong message type / order) | ⬜ | |
| E8 | **State-dependent behaviour** tested (instruction order) and edge cases (empty string, Unicode, very long text) | ⬜ | |

---

## F. String Formatter — application features

From the brief: _"String Formatter (change all letters to capital, snake_case, camelCase etc.)"_.
F1–F3 come straight from the brief; the rest are the team's proposed scope and need the **architect's sign-off**.

| ID | Feature | Owner | Status | Notes |
|:---|:--------|:-----:|:------:|:------|
| F1 | **UPPERCASE** (all letters to capitals) | R2 | ⬜ | From brief |
| F2 | **snake_case** | R2 | ⬜ | From brief |
| F3 | **camelCase** | R2 | ⬜ | From brief |
| F4 | lowercase | R2 | ⬜ | Proposed |
| F5 | PascalCase | R2 | ⬜ | Proposed |
| F6 | kebab-case | R2 | ⬜ | Proposed |
| F7 | Title Case / Sentence case | R2 | ⬜ | Proposed |
| F8 | SCREAMING_SNAKE_CASE | R2 | ⬜ | Proposed |
| F9 | Tokeniser that splits any input (spaces, `_`, `-`, camelCase humps) into words | R2 | ⬜ | Shared by all formats |
| F10 | Format a **whole text file** sent as a payload, returning formatted output | R2, R3 | ⬜ | Satisfies D4 |
| F11 | **Stateful**: set a default format for the session, then send text without naming the format | R2 | ⬜ | Satisfies A5 / C7 |
| F12 | **Stateful**: history of the session's conversions (`HISTORY` / `UNDO` / `CLEAR`) | R2 | ⬜ | Satisfies A5 / C7 |
| F13 | Instruction-order rules (e.g. `UNDO` with empty history returns an error) | R2 | ⬜ | Gives testable protocol errors |
| F14 | Client menu listing every format, plus a **quit** option | R3 | ⬜ | |

---

## G. Good practice & learning outcomes

| ID | Requirement | Owner | Status | Evidence / notes |
|:---|:------------|:-----:|:------:|:-----------------|
| G1 | **LO1** Design concepts and abstractions, e.g. a `Formatter` **interface** with one class per format (strategy pattern) | R1, R2 | ⬜ | |
| G2 | **LO1** **Inheritance hierarchy** (e.g. abstract base formatter, framework `Server`/`Client` subclasses) | ALL | ⬜ | |
| G3 | **LO1** **Exception handling**: custom exceptions, no swallowed errors, meaningful messages | ALL | ⬜ | |
| G4 | **LO1** **Reusable components** (e.g. shared protocol `enum Command` used by client, server and tests) | R1 | ⬜ | |
| G5 | **Encapsulation**: private fields, getters only where needed | ALL | ⬜ | |
| G6 | **JavaDoc** on every public class and method, generated with `mvn javadoc:javadoc` | ALL | ⬜ | |
| G7 | **Java naming conventions** and consistent formatting | ALL | ⬜ | Checked in code reviews (B10) |
| G8 | **LO2** **Collections** used appropriately (`Map` of command → formatter, `Deque` for history) | R2 | ⬜ | |
| G9 | **LO2** Searching / sorting / recursion where it fits (e.g. sort history, recursive tokenising) | R2 | ⬜ | Mention in presentations |
| G10 | **LO2** Awareness of **algorithm efficiency** (e.g. `StringBuilder`, O(n) processing) | R2 | ⬜ | |
| G11 | **LO3** Team roles understood and applied (each member presents their own role) | ALL | ⬜ | |

---

## H. Version control & team workflow

| ID | Requirement | Owner | Status | Evidence / notes |
|:---|:------------|:-----:|:------:|:-----------------|
| H1 | Single **shared team repository** | R1 | ✅ | This repo |
| H2 | Starter framework committed to `main` | R1 | ✅ | First commit on `main` |
| H3 | Role branches created: `server`, `client`, `testing`, `documentation` | R1 | 🟡 | `documentation` created |
| H4 | **Meaningful commit messages** on each person's branch (examined at marking) | ALL | ⬜ | |
| H5 | Branches **merged into `main` regularly** for integration (pull requests reviewed by the manager) | R1 | ⬜ | |
| H6 | README **team table** completed (names, IDs, roles, branches) | R1 | ⬜ | |
| H7 | README **sources table** completed (tutorials, references, AI tools used) | ALL | ⬜ | Required for academic honesty |

---

## I. Deliverables & submission (each member)

| ID | Requirement | Owner | Status | Evidence / notes |
|:---|:------------|:-----:|:------:|:-----------------|
| I1 | **Zip** of all artefacts you personally produced (code, design docs, test code) uploaded to **MyBeckett** | ALL | ⬜ | |
| I2 | **Version-control branches** you contributed to, identified | ALL | ⬜ | Listed in README team table |
| I3 | **Link to the GitHub repository** submitted on MyBeckett | ALL | ⬜ | |
| I4 | **Your own presentation slides** uploaded to MyBeckett | ALL | ⬜ | |
| I5 | Work of others **fully acknowledged and referenced** | ALL | ⬜ | Sources table |
| I6 | The application chosen is **registered on MyBeckett** (one team per application) | R1 | ⬜ | Confirm String Formatter is reserved for us |

---

## J. Final team presentation

The presentation is the **main way the work is assessed**. It is a technical walkthrough of how the system was built, not just a product demo.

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

---

## Planned documentation layout (`docs/`)

```
docs/
├── PROJECT_REQUIREMENTS.md     ← this checklist
├── design/
│   ├── architecture.md          (B2)
│   └── client-ui.md             (B6)
├── protocol/
│   └── PROTOCOL.md              (B3, B4, B5)
├── uml/                         (B7, B8)
├── reviews/                     (B10)
└── testing/
    ├── UAT.md                   (B11)
    └── UAT-results.md           (B12)
```
