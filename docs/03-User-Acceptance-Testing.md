# String Formatter — User Acceptance Testing (UAT)

| | |
|---|---|
| **Owner** | System Architect |
| **Version** | 1.0 |
| **Environment** | Server and client run on two separate terminals (ideally two machines on the same network) |

## 1. What UAT is, and how it differs from the JUnit tests

| | JUnit tests (Test Engineer) | UAT (Architect) |
|---|---|---|
| **Who/what** | Automated "dummy client" | A real person using the real client |
| **Checks** | Server follows the protocol exactly | The whole product meets the **user's needs** end-to-end |
| **Covers client?** | No | **Yes**: input parsing, file handling, messages, usability |
| **Written as** | Java test methods | User stories + Given/When/Then scenarios |

UAT is the final sign-off: "would a user accept this product?"

## 2. User stories

| ID | As a… | I want to… | So that… |
|---|---|---|---|
| US1 | developer | convert a phrase to camelCase, snake_case, etc. | I can name variables consistently |
| US2 | writer | change text to UPPER, Title or Sentence case | I can fix capitalisation quickly |
| US3 | user | find out which style some text is in | I know what I'm working with |
| US4 | user | load text and apply several conversions in a row, undoing mistakes | I can experiment safely |
| US5 | user | convert the contents of a file and save the result | I don't have to copy and paste large text |
| US6 | user | see clear messages when I make a mistake | I know how to fix it |
| US7 | user | see my session history and statistics | I can review what I did |
| US8 | user | connect to a server on another machine using a config file | I don't need to retype settings |

## 3. Acceptance test cases

Tester fills in **Actual**, **Result** (Pass/Fail), and initials/date. Attach screenshots for the presentation.

| ID | Story | Given | When (user types) | Then (expected) | Actual | Result |
|---|---|---|---|---|---|---|
| UAT-01 | US8 | server running on port 2048, `client.properties` has `name=alice` | start the client | `WELCOME alice` shown, `>` prompt | `WELCOME alice`, then the `>` prompt | ✅ Pass |
| UAT-02 | US8 | server **not** running | start the client | friendly "Cannot connect to localhost:2048" message, no stack trace, exits | `Cannot connect to localhost:2048 - is the server running?`, no stack trace, exits | ✅ Pass |
| UAT-03 | US1 | connected | `format snake Hello World` | `hello_world` | `hello_world` | ✅ Pass |
| UAT-04 | US1 | connected | `format camel XMLHttpRequest` | `xmlHttpRequest` | `xmlHttpRequest` | ✅ Pass |
| UAT-05 | US1 | connected | `format constant user-id 2 value` | `USER_ID_2_VALUE` | `USER_ID_2_VALUE` | ✅ Pass |
| UAT-06 | US1 | connected | `format kebab myVariableName` | `my-variable-name` | `my-variable-name` | ✅ Pass |
| UAT-07 | US2 | connected | `format sentence hELLO there. how ARE you?` | `Hello there. How are you?` | `Hello there. How are you?` | ✅ Pass |
| UAT-08 | US2 | connected | `format title the quick brown fox` | `The Quick Brown Fox` | `The Quick Brown Fox` | ✅ Pass |
| UAT-09 | US3 | connected | `detect user_account_id` | `SNAKE` | `Detected style: SNAKE` | ✅ Pass |
| UAT-10 | US3 | connected | `detect HelloWorld` | `PASCAL` | `Detected style: PASCAL` | ✅ Pass |
| UAT-11 | US4 | connected | `load user account id` → `apply pascal` → `apply kebab` → `undo` | `Loaded 15 characters` → `UserAccountId` → `user-account-id` → `UserAccountId` | `Loaded 15 characters` → `UserAccountId` → `user-account-id` → `UserAccountId` | ✅ Pass |
| UAT-12 | US4 | fresh session, nothing loaded | `apply camel` | `[ERROR 409] Nothing loaded - use LOAD first` with hint | `[ERROR 409] Nothing loaded - use LOAD first - type 'load <text>' or 'loadfile <file name>'` | ✅ Pass (see D-01) |
| UAT-13 | US4 | just loaded, nothing applied | `undo` | `[ERROR 410] Nothing to undo` | `[ERROR 410] Nothing to undo - there is nothing to undo yet` | ✅ Pass |
| UAT-14 | US5 | `docs/uat-files/input.txt` (3 lines of text) copied to the project folder | `loadfile input.txt` → `apply upper` → `save out.txt` | `out.txt` contains the 3 lines in upper case, **line breaks preserved** | `Loaded 117 characters from input.txt`; `out.txt` has the 3 lines in upper case on separate lines | ✅ Pass |
| UAT-15 | US5 | no such file | `loadfile missing.txt` | `File not found: missing.txt`, session continues | `File not found: missing.txt`, next command still worked | ✅ Pass |
| UAT-16 | US6 | connected | `format sponge hi` | `[ERROR 422] Unknown style 'SPONGE' - type 'styles' to see valid styles` | `[ERROR 422] Unknown style 'SPONGE' - type 'styles' to see valid styles` | ✅ Pass |
| UAT-17 | US6 | connected | `frobnicate` | `Unknown command - type 'help'` (rejected by the client, nothing sent) | `Unknown command - type 'help'` | ✅ Pass |
| UAT-18 | US6 | connected | `format snake !!!` | `[ERROR 424] Text contains no words to format` | `[ERROR 424] Text contains no words to format` | ✅ Pass |
| UAT-19 | US6 | connected | `format` (no args) | `Usage: format <style> <text>` (checked by the client, nothing sent) | `Usage: format <style> <text>` | ✅ Pass |
| UAT-20 | US7 | after UAT-03…11 | `history` | numbered list, one per line, oldest first | 15 numbered entries, `1 FORMAT SNAKE` … `15 APPLY UPPER` | ✅ Pass |
| UAT-21 | US7 | after UAT-03…11 | `stats` | three lines: `Requests: …`, `Formats: …`, `Most used: …` | `Requests: 22`, `Formats: 9`, `Most used: KEBAB` | ✅ Pass |
| UAT-22 | — | connected | `styles` | all 11 style names, one per line, A–Z | 11 names, `CAMEL` … `UPPER`, A–Z | ✅ Pass |
| UAT-23 | — | connected | `help` | command table shown, nothing sent to server | command list shown | ✅ Pass |
| UAT-24 | — | **two** clients connected | client A `load aaa`, client B `show` | client B gets `409` (sessions are independent) | client B got `[ERROR 409]`; client A's `show` still gave `aaa` | ✅ Pass |
| UAT-25 | — | connected | `quit` | `GOODBYE`, client exits, server keeps running for other clients | `GOODBYE`, client exits; server kept serving other clients | ✅ Pass |

## 4. Acceptance criteria for sign-off
- All of UAT-01 … UAT-25 pass, **or** each failure has a logged defect with an agreed decision (fix / accept as known limitation).
- No unhandled exception or stack trace visible to the user in any test.
- Server survives every test without restarting.

## 5. Defect log

| Defect ID | UAT ID | Description | Severity (High/Med/Low) | Assigned to | Fixed in commit | Retest result |
|---|---|---|---|---|---|---|
| D-01 | UAT-12 | The 409 message repeats itself: "use LOAD first - type 'load &lt;text&gt;'…" | Low | Client | Not fixed (accepted) | Works correctly; wording only |

## 6. UAT runs

| Run | Date | Build / commit | Tester | Passed | Failed | Notes |
|---|---|---|---|---|---|---|
| 1 | 16/12/2026 | `main` @ `271442e` | Architect | 25/25 | 0 | Server (`ServerMain`) and clients (`ClientMain`) run as separate programs; UAT-24 used two clients at the same time |
| 2 (retest) | | | | /25 | | Run again if `main` changes before submission |

**Sign-off:** Run 1 passed 25/25 and is accepted by the Team Manager / System Architect. Date: 16/12/2026
