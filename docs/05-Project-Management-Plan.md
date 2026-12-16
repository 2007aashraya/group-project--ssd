# String Formatter — Project Management Plan

| | |
|---|---|
| **Owner** | Team Manager |
| **Deadline** | Presentation in labs, week commencing **11 January 2027** |
| **Today** | 4 December 2026: about 5 weeks left, including the Christmas break |

## 1. Team

| Role | Name | GitHub username | Main branch prefix |
|---|---|---|---|
| Team Manager / Architect | *(you)* | | `documentation` |
| Server-Side Programmer | | | `server` |
| Client-Side Programmer | | | `client` |
| Automated Test Engineer | | | `testing` |

Also fill in the team table in the repo's top-level `README.md`. The template asks for name, student ID, role and contribution branches, plus **every source used, including AI tools**.

## 2. Schedule

| Week | Dates | Milestone | Architect tasks | Others |
|---|---|---|---|---|
| 1 | 4–6 Dec | **M1: Kick-off** | Create the team repo from `ssd-2026-team-template` + the 4 branches, share spec v0.2, hold kick-off meeting | Read spec and the framework `App` classes, comment on the spec |
| 2 | 7–13 Dec | **M2: Spec frozen (v1.0)** | Resolve comments, freeze spec, merge `shared` package to `main` so everyone builds on it | Server: WordSplitter + 11 formatters. Client: connect + REPL. Tester: `ServerTest` subclass + HELLO tests |
| 3 | 14–20 Dec | **M3: First end-to-end** | Integration support; review PRs (R1, R2); first `FORMAT` working client→server | Server: applyLogic switch + ClientSession. Client: all commands. Tester: protocol + error-code tests |
| 4 | 21 Dec–3 Jan | Christmas (reduced) | Async check-ins on group chat; review PRs as they arrive (R3, R4) | Finish features; tests for buffer/undo/stats |
| 5 | 4–10 Jan | **M4: Feature freeze (Mon 4 Jan) → M5: Release (Fri 8 Jan)** | Run UAT (2 runs), final code review (R6), update UML to final code, prepare slides, rehearse team presentation | Fix defects from UAT/reviews only; slides |
| 6 | w/c 11 Jan | **M6: Presentation + submission** | Submit zip + slides + GitHub link to MyBeckett | Same |

```mermaid
gantt
    dateFormat  YYYY-MM-DD
    title String Formatter plan
    section Architect
    Spec draft and repo          :done, a1, 2026-12-04, 3d
    Spec freeze v1.0             :a2, 2026-12-07, 5d
    Shared module                :a3, 2026-12-08, 4d
    Code reviews R1-R5           :a4, 2026-12-14, 21d
    UAT runs                     :a5, 2027-01-05, 4d
    UML final + review R6        :a6, 2027-01-05, 4d
    Slides and rehearsal         :a7, 2027-01-07, 4d
    section Server
    Formatters and WordSplitter  :s1, 2026-12-08, 7d
    Server loop and session      :s2, 2026-12-14, 14d
    section Client
    Connect and REPL             :c1, 2026-12-08, 7d
    Commands, files, rendering   :c2, 2026-12-14, 14d
    section Tests
    Harness and HELLO tests      :t1, 2026-12-08, 7d
    Full protocol test suite     :t2, 2026-12-14, 21d
    section Milestones
    Feature freeze               :milestone, m4, 2027-01-04, 0d
    Presentation                 :milestone, m6, 2027-01-11, 0d
```

## 3. Git / version-control strategy

This follows the workflow recommended in the framework template's README:

```
main             ← integration; only changed through reviewed Pull Requests
 ├─ documentation   ← Architect: docs/ (spec, UML, UAT, reviews, plan) + StringFormatterApp/shared
 ├─ server          ← Server programmer: StringFormatterApp/server
 ├─ client          ← Client programmer: StringFormatterApp/client
 └─ testing         ← Test engineer: src/test/java/StringFormatterApp
```

Rules:
1. Nobody commits directly to `main`. Turn on branch protection in GitHub settings.
2. Each branch is merged into `main` regularly (at least weekly) via a PR that needs **one approval from the architect**. Those approvals are your code-review evidence.
3. After a merge, others pull `main` into their branch to stay integrated.
4. Commit early and often with `type(scope): summary` messages (see Code Review doc §1). The template README says commit messages are examined during marking.
5. Spec changes are committed on `documentation` and bump the version in the change log.
6. Before the presentation, tag `main` as `v1.0`.
7. Never edit the framework package `App`.

The brief asks each member to **identify the branches they contributed to**, so keep the branch prefixes consistent.

## 4. Meeting log

| # | Date | Attendees | Discussed | Decisions | Actions (who, by when) |
|---|---|---|---|---|---|
| 1 | | | Kick-off, roles, spec v0.1 walkthrough | | |
| 2 | | | Spec comments → v1.0 freeze | | |
| 3 | | | First integration | | |
| 4 | | | Progress after Christmas, feature freeze | | |
| 5 | | | UAT results, presentation rehearsal | | |

## 5. Progress tracker

Use a **GitHub Projects** board (To do / In progress / In review / Done), one card per class or feature. Screenshot it weekly; screenshots over time make a good "monitoring" slide.

| Feature | Owner | Spec ref | Status | PR | Tested (JUnit) | UAT |
|---|---|---|---|---|---|---|
| Shared package (Command, StatusCode, Protocol, ConfigReader) | Architect | §3, §8 | Done | #1 | n/a | n/a |
| WordSplitter + 6 identifier styles | Server | §5.2–5.3 | Done | #2 | ✅ | ✅ UAT-03–06 |
| 5 text styles | Server | §5.1 | Done | #2 | ✅ | ✅ UAT-07–08 |
| DETECT | Server | §5.4 | Done | #2 | ✅ | ✅ UAT-09–10 |
| HELLO/BYE + state machine | Server | §4 | Done | #2 | ✅ | ✅ UAT-01, 25 |
| LOAD/APPLY/UNDO/SHOW | Server | §3.2 | Done | #2 | ✅ | ✅ UAT-11–13 |
| HISTORY/STATS | Server | §3.2 | Done | #2 | ✅ | ✅ UAT-20–21 |
| Command loop + help | Client | §7 | Done | #3 | n/a | ✅ UAT-17, 19, 23 |
| loadfile/save | Client | §7.2 | Done | #3 | n/a | ✅ UAT-14–15 |
| Error rendering | Client | §7.3 | Done | #3 | n/a | ✅ UAT-12, 16, 18 |
| Config file formats + files | Architect | §8 | Done | #1 | n/a | n/a |
| Reading config in ServerMain / ClientMain | Server+Client | §8 | Done | #2, #3 | n/a | ✅ UAT-01–02 |
| JUnit test suite (100 tests) | Tester | §10 | Done | #4 | ✅ | n/a |
| JavaDoc fixes from review R6 | Server | — | Done | #5 | ✅ | n/a |

**Status on 16/12/2026:** all features merged into `main`; `mvn clean test` passes 102/102; UAT run 1 passed 25/25. Ahead of the feature-freeze milestone (M4, 4 Jan).

## 6. Risk register

| Risk | Likelihood | Impact | Mitigation |
|---|---|---|---|
| Team members disagree on message format | Medium | High | Single spec + **shared module** that all code uses |
| Low activity over Christmas | High | Medium | Core FORMAT path working end-to-end **before** 20 Dec; async check-ins |
| A member drops out / goes silent | Low | High | Weekly progress tracker; escalate to tutor early; small PRs so work isn't lost |
| Framework misunderstood | Medium | High | Architect builds the skeleton project on the framework in week 2 for everyone to start from |
| Merge conflicts | Medium | Medium | Separate packages per role; frequent small PRs into `main` |
| UML doesn't match final code | Medium | Medium (marked criterion) | Reconciliation checklist (UML doc §8) in week 5 |
| Presentation over 5 minutes | Medium | Medium | Timed rehearsal on 8 Jan |
