# String Formatter: System Design Specification

| | |
|---|---|
| **Module** | Software Systems Development (CRN 12391), Component 1 |
| **Written by** | Team Manager / System Architect |
| **Version** | 1.0 |
| **Framework** | SSD Comms Framework (`App` package), Java 21, Maven, JUnit 5 |

> This document is the **plan everyone follows**. The server programmer builds the server from it, the client programmer builds the client from it, and the test engineer writes JUnit tests from it. If something needs to change, tell the architect, who updates this document and the change log (§13).

---

## 1. What the application does

**String Formatter** is a client/server program. The user types some text into the **client**, picks a style (for example snake_case), and the client sends it to the **server**. The server converts the text and sends the result back.

Example: `Hello World` → `hello_world` (SNAKE), `helloWorld` (CAMEL), `HELLO WORLD` (UPPER).

The server also **remembers things for each connected user** (this is the "state" the brief asks for):
- the user's name (they must say `HELLO` first),
- a **working text** (the "buffer") that can be changed step by step,
- an **undo list** so the user can go back,
- a **history** of what they did, and some **statistics**.

Because of this, the same command can give different answers depending on what happened before. For example, `UNDO` only works if something was changed earlier.

**Not included:** a GUI, user accounts, or saving data after the server stops.

---

## 2. Architecture

```mermaid
flowchart LR
    U([User]) -->|types commands| C[Client<br/>StringFormatterClient]
    C -->|messages through DataChannel| S[Server<br/>StringFormatterServer]
    S -->|result or error message| C
    C -->|shows result / saves file| U
    T[JUnit tests<br/>act as a client] -->|messages through DataChannel| S
    subgraph shared["StringFormatterApp.shared (used by all)"]
      P[Command, StatusCode, Protocol, ConfigReader]
    end
```

### 2.1 Components and owners

| Component | Package / folder | Owner |
|---|---|---|
| Shared classes (protocol rules in code) | `StringFormatterApp.shared` | Architect (**done**) |
| Server | `StringFormatterApp.server` | Server programmer |
| Client | `StringFormatterApp.client` | Client programmer |
| JUnit tests | `src/test/java/StringFormatterApp` | Test engineer |
| Design documents | `docs/` | Architect (**done**) |
| Config files | `server.properties`, `client.properties` | Architect (**done**) |

### 2.2 How we use the SSD Comms Framework

We **do not edit** the `App` package. We extend it:

| Framework class | What it does | Our class |
|---|---|---|
| `Server` | Waits for clients and starts a new thread for each one, then calls `applyLogic(channel)` | `StringFormatterServer extends Server` |
| `Client` | Connects to the server, then calls `applyLogic(channel)` | `StringFormatterClient extends Client` |
| `DataChannel` | Sends and receives **typed** messages: `sendString`, `sendInt`, `sendEnum`, `sendData`, `sendErrorMessage`, and the matching `receive…` methods | used by everyone |
| `ServerTest` | JUnit base class that starts the server and gives a `channel` to talk to it | `StringFormatterServerTest extends ServerTest` |
| `ProtocolViolationException` | Thrown when a message of the **wrong type** arrives (e.g. an int when a string was expected) | caught by server and client |
| `ErrorReportException` | Thrown on the client when the server sent `sendErrorMessage(...)` | caught by client and tests |

**Four facts about the framework the whole team must know:**
1. The framework checks the **type** of every message. If you send an `int` when the other side expects a `String`, both sides get a `ProtocolViolationException`.
2. If the server calls `sendErrorMessage("...")`, the client's next `receive…` call throws `ErrorReportException` with that text.
3. Strings can be up to 65,535 bytes. Our limit of 10,000 characters is safely below this.
4. The framework uses **the same server object for every client**. So each client's data must be stored in a **new `ClientSession` object created inside `applyLogic`**, not in fields of the server class. Otherwise two users would share the same buffer.

### 2.3 Fair split of work between server and client

| Server does | Client does |
|---|---|
| All 11 conversions and style detection | Reads what the user types and works out the command |
| Remembers each user's session (buffer, undo, history, stats) | Reads files and sends them (`loadfile`) |
| Checks requests and sends error messages | Saves results to files (`save`) |
| Receives file data | Shows results and friendly error messages |
| Reads `server.properties` | Reads `client.properties`, connects, shows `help` |

---

## 3. Communication protocol

### 3.1 Basic rules
- Port **2048** (the framework's default), can be changed in the config files.
- The client sends **one full request**, then waits for **one full response**, then sends the next request.
- Every request starts with a **`Command` enum value** (see `shared/Command.java`), followed by its parameters in the order given below.

Notation used below:

| Written as | Sender calls | Receiver calls |
|---|---|---|
| `ENUM(X)` | `channel.sendEnum(Command.X)` | `channel.receiveEnum(Command.class)` |
| `STRING(s)` | `channel.sendString(s)` | `channel.receiveString()` |
| `INT(n)` | `channel.sendInt(n)` | `channel.receiveInt()` |
| `DATA` | `channel.sendData(inputStream, length)` | `channel.receiveData(outputStream)` |
| `ERROR(msg)` | `channel.sendErrorMessage(msg)` | the next `receive…` throws `ErrorReportException` |

**Why the command is an enum but the style is a String:** an enum means the client can never send a misspelt command. The style is a `String` so the server can check it and reply `UNKNOWN_STYLE` if it's wrong, and so the client doesn't need to know the list of styles (it can ask with `STYLES`).

### 3.2 Command table

| Command | Client sends after `ENUM(cmd)` | Server replies (success) | What changes on the server |
|---|---|---|---|
| `HELLO` | `STRING(name)` | `STRING("WELCOME " + name)` | session starts |
| `STYLES` | nothing | `INT(11)` then 11 × `STRING(style name)`, **sorted A–Z** | nothing |
| `FORMAT` | `STRING(style)`, `STRING(text)` | `STRING(result)` | history + stats updated |
| `DETECT` | `STRING(text)` | `STRING(style name)` | history updated |
| `LOAD` | `STRING(text)` | `INT(number of characters)` | buffer = text, undo list emptied, history updated |
| `LOADFILE` | `DATA` (the file's bytes) | `INT(number of characters)` | same as `LOAD` |
| `APPLY` | `STRING(style)` | `STRING(new buffer)` | old buffer added to undo list, buffer = result, history + stats updated |
| `UNDO` | nothing | `STRING(previous buffer)` | buffer = last item taken off the undo list, history updated |
| `SHOW` | nothing | `STRING(buffer)` | nothing |
| `HISTORY` | nothing | `INT(n)` then n × `STRING(entry)` | nothing |
| `STATS` | nothing | `INT(total requests)`, `INT(total formats)`, `STRING(most used style)` | nothing |
| `BYE` | nothing | `STRING("GOODBYE")`, then the server ends the connection | session ends |

**Extra details:**
- Style names are **not case-sensitive**: `snake`, `Snake` and `SNAKE` all work (the server uses `toUpperCase()`). The text itself is kept exactly as typed, including newlines.
- **History** entries look like `"1 FORMAT SNAKE"`, `"2 LOAD"`, `"3 APPLY PASCAL"`. Only **successful** `FORMAT`, `DETECT`, `LOAD`, `LOADFILE`, `APPLY` and `UNDO` are added. Only the last **20** are kept, with the oldest removed first. Numbers keep counting up.
- **Undo list** holds at most **20** old buffers. If it's full, the oldest one is removed.
- **STATS:**
  - *total requests* counts every request in this session, including failed ones and this `STATS` request.
  - *total formats* counts successful `FORMAT` and `APPLY` requests.
  - *most used style* is the style used most often. If two styles are tied, the one that comes first alphabetically wins. If none has been used yet, it's `"NONE"`.
- `LOADFILE` bytes are turned back into text as UTF-8.

### 3.3 Errors

If a request can't be done, the server sends **one** `ERROR(msg)` instead of the normal reply, and then waits for the next request. **The connection stays open.**

Error message format (use `StatusCode.toErrorMessage(detail)`):

```
<number> <NAME>: <detail>          e.g.   422 UNKNOWN_STYLE: Unknown style 'SPONGE'
```

| Number | Name | When it happens | Detail text to use |
|---|---|---|---|
| 400 | `BAD_REQUEST` | name or text is empty or only spaces | `Text must not be empty` (or `Name must not be empty`) |
| 401 | `HELLO_REQUIRED` | any command except `HELLO`/`BYE` before `HELLO` | `Send HELLO first` |
| 403 | `ALREADY_STARTED` | `HELLO` sent a second time | `Session already started` |
| 409 | `EMPTY_BUFFER` | `APPLY` or `SHOW` before anything was loaded | `Nothing loaded - use LOAD first` |
| 410 | `NOTHING_TO_UNDO` | `UNDO` when the undo list is empty | `Nothing to undo` |
| 413 | `TEXT_TOO_LONG` | text longer than 10,000 characters | `Text exceeds 10000 characters` |
| 422 | `UNKNOWN_STYLE` | style name isn't one of the 11 in §5 | `Unknown style 'SPONGE'` (the name as sent, in upper case) |
| 424 | `NO_WORDS` | CAMEL/PASCAL/SNAKE/CONSTANT/KEBAB/DOT on text with no letters or digits | `Text contains no words to format` |
| 500 | `SERVER_ERROR` | any unexpected exception (the server must never crash) | `Internal error` |

**If several things are wrong, check in this order:** 401/403 → 400 → 413 → 422 → 409/410 → 424.

**Wrong message type** (e.g. the client sends an `INT` instead of a `STRING`): the framework handles this. The server just catches `ProtocolViolationException`, prints it, and carries on. It must **not** send an extra error message.

### 3.4 Two important rules

> **Rule 1: read everything first.** The server must receive **all** the parameters of a request **before** checking anything. Example: for `FORMAT` before `HELLO`, the server still reads the style and the text, then sends the 401 error. If it didn't, the unread messages would mess up the next request.

> **Rule 2: one session per client.** `applyLogic` starts with `ClientSession session = new ClientSession();`, a local variable, never a field.

---

## 4. Session states

```mermaid
stateDiagram-v2
    [*] --> CONNECTED : client connects
    CONNECTED --> READY : HELLO
    CONNECTED --> CONNECTED : other command → error 401
    CONNECTED --> CLOSED : BYE
    READY --> READY : FORMAT, DETECT, LOAD, LOADFILE, APPLY,\nUNDO, SHOW, HISTORY, STYLES, STATS
    READY --> READY : HELLO again → error 403
    READY --> CLOSED : BYE
    CLOSED --> [*]
```

A simple `boolean started` in `ClientSession` is enough for CONNECTED (false) and READY (true). CLOSED means the loop in `applyLogic` stops.

What `ClientSession` stores:

| Field | Type | Meaning |
|---|---|---|
| `started` | `boolean` | true after HELLO |
| `clientName` | `String` | name from HELLO |
| `buffer` | `String` | the working text (`null` = nothing loaded) |
| `undoList` | `Stack<String>` | old buffers (max 20) |
| `history` | `ArrayList<String>` | last 20 operations |
| `historyCounter` | `int` | number for the next history entry |
| `styleCounts` | `HashMap<String, Integer>` | how many times each style was used |
| `requestCount` | `int` | all requests |
| `formatCount` | `int` | successful FORMAT + APPLY |

---

## 5. Formatting rules (exact, so everyone gets the same answers)

All text is **trimmed** (spaces at the start and end removed) before converting.

### 5.1 Text styles (keep the words and punctuation, only change capitals)

| Style | Rule | `the qUICK brown-fox. it RAN!` becomes |
|---|---|---|
| `UPPER` | all capitals | `THE QUICK BROWN-FOX. IT RAN!` |
| `LOWER` | all small letters | `the quick brown-fox. it ran!` |
| `TITLE` | first letter of each space-separated word capital, rest small | `The Quick Brown-fox. It Ran!` |
| `SENTENCE` | all small, then capital at the start and after `.` `!` `?` followed by a space | `The quick brown-fox. It ran!` |
| `TOGGLE` | every capital becomes small and every small becomes capital | `THE Quick BROWN-FOX. IT ran!` |

### 5.2 Splitting text into words (used by the 6 identifier styles)

Go through the text one character at a time:
1. A character that is **not a letter or digit** (space, `_`, `-`, `.`, `,` …) ends the current word.
2. A **capital letter after a small letter or digit** starts a new word: `helloWorld` → `hello`, `World`.
3. A **capital letter that comes after a capital and is followed by a small letter** starts a new word: `XMLHttp` → `XML`, `Http`.
4. Digits stay in the word they're in: `utf8String` → `utf8`, `String`.
5. All words are made small letters at the end.

| Input | Words |
|---|---|
| `hello world` | `hello`, `world` |
| `helloWorld` | `hello`, `world` |
| `XMLHttpRequest` | `xml`, `http`, `request` |
| `user_id-2 value` | `user`, `id`, `2`, `value` |
| `  Hello,   WORLD!  ` | `hello`, `world` |
| `MAX_RETRY_COUNT` | `max`, `retry`, `count` |
| `!!! ---` | *(no words)* → error 424 |

### 5.3 Identifier styles (join the words together)

| Style | How words are joined | `hello world` | `XMLHttpRequest` | `user_id-2 value` |
|---|---|---|---|---|
| `CAMEL` | first word small, others start with a capital, nothing between | `helloWorld` | `xmlHttpRequest` | `userId2Value` |
| `PASCAL` | every word starts with a capital, nothing between | `HelloWorld` | `XmlHttpRequest` | `UserId2Value` |
| `SNAKE` | small letters, `_` between | `hello_world` | `xml_http_request` | `user_id_2_value` |
| `CONSTANT` | capitals, `_` between | `HELLO_WORLD` | `XML_HTTP_REQUEST` | `USER_ID_2_VALUE` |
| `KEBAB` | small letters, `-` between | `hello-world` | `xml-http-request` | `user-id-2-value` |
| `DOT` | small letters, `.` between | `hello.world` | `xml.http.request` | `user.id.2.value` |

(A word that starts with a digit, like `2`, has no letter to capitalise, so it stays the same.)

### 5.4 Detecting the style (`DETECT`)

Trim the text, then check these rules **in order**. The first one that matches is the answer.

| # | Check | Answer |
|---|---|---|
| 0 | text has no letters at all | `NONE` |
| | **If the text has a space in it:** | |
| 1 | text equals text converted to UPPER | `UPPER` |
| 2 | text equals text converted to LOWER | `LOWER` |
| 3 | text equals text converted to TITLE | `TITLE` |
| 4 | text equals text converted to SENTENCE | `SENTENCE` |
| 5 | none of the above | `MIXED` |
| | **If the text has no spaces, use `text.matches(regex)`:** | |
| 6 | `[a-z0-9]+` | `LOWER` |
| 7 | `[A-Z0-9]+` | `UPPER` |
| 8 | `[A-Z][a-z0-9]*` | `TITLE` |
| 9 | `[A-Z][A-Z0-9]*(_[A-Z0-9]+)+` | `CONSTANT` |
| 10 | `[a-z][a-z0-9]*(_[a-z0-9]+)+` | `SNAKE` |
| 11 | `[a-z][a-z0-9]*(-[a-z0-9]+)+` | `KEBAB` |
| 12 | `[a-z][a-z0-9]*(\.[a-z0-9]+)+` | `DOT` |
| 13 | `[a-z][a-z0-9]*([A-Z][a-z0-9]*)+` | `CAMEL` |
| 14 | `[A-Z][a-z0-9]+([A-Z][a-z0-9]*)+` | `PASCAL` |
| 15 | none of the above | `MIXED` |

Examples: `hello_world` → SNAKE, `helloWorld` → CAMEL, `HelloWorld` → PASCAL, `HELLO_WORLD` → CONSTANT, `Hello world` → SENTENCE, `Hello World` → TITLE, `hello` → LOWER, `123` → NONE, `XMLHttpRequest` → MIXED (known limitation: words that start with an acronym).

(In Java code the regex for DOT is written `"[a-z][a-z0-9]*(\\.[a-z0-9]+)+"`, with a double backslash.)

---

## 6. Full example session (the tests should copy this)

| # | Client sends | Server replies |
|---|---|---|
| 1 | `ENUM(FORMAT)` `STRING("SNAKE")` `STRING("hello")` | `ERROR("401 HELLO_REQUIRED: Send HELLO first")` |
| 2 | `ENUM(HELLO)` `STRING("alice")` | `STRING("WELCOME alice")` |
| 3 | `ENUM(HELLO)` `STRING("alice")` | `ERROR("403 ALREADY_STARTED: Session already started")` |
| 4 | `ENUM(FORMAT)` `STRING("snake")` `STRING("Hello World")` | `STRING("hello_world")` |
| 5 | `ENUM(FORMAT)` `STRING("SPONGE")` `STRING("Hello")` | `ERROR("422 UNKNOWN_STYLE: Unknown style 'SPONGE'")` |
| 6 | `ENUM(APPLY)` `STRING("CAMEL")` | `ERROR("409 EMPTY_BUFFER: Nothing loaded - use LOAD first")` |
| 7 | `ENUM(LOAD)` `STRING("user account id")` | `INT(15)` |
| 8 | `ENUM(APPLY)` `STRING("PASCAL")` | `STRING("UserAccountId")` |
| 9 | `ENUM(APPLY)` `STRING("KEBAB")` | `STRING("user-account-id")` |
| 10 | `ENUM(UNDO)` | `STRING("UserAccountId")` |
| 11 | `ENUM(UNDO)` | `STRING("user account id")` |
| 12 | `ENUM(UNDO)` | `ERROR("410 NOTHING_TO_UNDO: Nothing to undo")` |
| 13 | `ENUM(DETECT)` `STRING("user_account_id")` | `STRING("SNAKE")` |
| 14 | `ENUM(HISTORY)` | `INT(7)` then `"1 FORMAT SNAKE"`, `"2 LOAD"`, `"3 APPLY PASCAL"`, `"4 APPLY KEBAB"`, `"5 UNDO"`, `"6 UNDO"`, `"7 DETECT"` |
| 15 | `ENUM(STATS)` | `INT(15)` `INT(3)` `STRING("KEBAB")` |
| 16 | `ENUM(BYE)` | `STRING("GOODBYE")`, then the connection closes |

Why step 15 says KEBAB: KEBAB, PASCAL and SNAKE were each used once, so it's a tie, and KEBAB comes first alphabetically.

---

## 7. Client design (command line)

### 7.1 Starting
- `ClientMain` reads `client.properties` (host, port, name), creates `StringFormatterClient`, and calls `start(host, port)`.
- `Driver` starts the server and one client on the same computer, which is handy for demos (like `StarterApp.Driver`).
- As soon as it connects, the client **sends `HELLO` with the name from the config** and prints the welcome.
- If the server isn't running, print `Cannot connect to <host>:<port> - is the server running?`. Never show a stack trace.

### 7.2 What the user types

The prompt is `> ` (the framework's `outputPrompt()`). The client splits the line into the first word (the command) and the rest.

| User types | Client sends | Client shows |
|---|---|---|
| `format <style> <text>` | `ENUM(FORMAT)` `STRING(style)` `STRING(text)` | the result |
| `detect <text>` | `ENUM(DETECT)` `STRING(text)` | `Detected style: SNAKE` |
| `load <text>` | `ENUM(LOAD)` `STRING(text)` | `Loaded 15 characters` |
| `loadfile <file name>` | `ENUM(LOADFILE)` `DATA(file)` | `Loaded 120 characters from input.txt` |
| `apply <style>` | `ENUM(APPLY)` `STRING(style)` | the new text |
| `undo` | `ENUM(UNDO)` | the text after undo |
| `show` | `ENUM(SHOW)` | the current text |
| `history` | `ENUM(HISTORY)` | one entry per line |
| `styles` | `ENUM(STYLES)` | one style per line |
| `stats` | `ENUM(STATS)` | `Requests: 15`, `Formats: 3`, `Most used: KEBAB` on three lines |
| `save <file name>` | nothing (done by the client) | `Saved to out.txt` (writes the **last result** to the file) |
| `help` | nothing | list of commands |
| `quit` | `ENUM(BYE)` | `GOODBYE`, then the client stops |
| anything else | nothing | `Unknown command - type 'help'` |
| missing parts (e.g. `format snake`) | nothing | a usage line, e.g. `Usage: format <style> <text>` |

**For `loadfile`:** check that the file exists **before** sending `ENUM(LOADFILE)`. If it doesn't, print `File not found: <name>` and send nothing. Otherwise send it like this:
```java
File file = new File(fileName);
channel.sendEnum(Command.LOADFILE);
channel.sendData(new FileInputStream(file), (int) file.length());
```

### 7.3 Showing errors
- `ErrorReportException e`: print `[ERROR 422] Unknown style 'SPONGE'`, using `StatusCode.fromErrorMessage(e.getMessage())` and `StatusCode.getDetail(e.getMessage())`. Add a hint for some codes, e.g. 422 → `Type 'styles' to see valid styles`, 401 → `Restart the client`, 409 → `Use load first`.
- `ProtocolViolationException`: print `Protocol error: ` plus the message, and keep going.

---

## 8. Config file formats

Both are normal Java `.properties` files (`key=value`, lines starting with `#` are comments). They are read with `shared.ConfigReader`. If the file or a key is missing, or a number is invalid, the default from `shared.Protocol` is used.

**`server.properties`** (in the project folder)
```properties
# Port the server listens on
port=2048
# Longest text allowed (characters)
maxTextLength=10000
# Maximum undo items and history entries per user
maxHistory=20
```

**`client.properties`** (in the project folder)
```properties
# Computer running the server
host=localhost
# Port of the server
port=2048
# Name sent with HELLO
name=guest
```

---

## 9. Class design (summary; full diagrams are in `02-UML-Models.md`)

| Package | Class | Job |
|---|---|---|
| shared | `Command` (enum) | the 12 commands |
| shared | `StatusCode` (enum) | error numbers, build and read error messages |
| shared | `Protocol` | constants (port, limits, fixed words) |
| shared | `ConfigReader` | reads `.properties` files with defaults |
| server | `StringFormatterServer extends Server` | `applyLogic`: loop, `switch` on the command, one private method per command |
| server | `ServerMain` | `main`: read config, start server |
| server | `ClientSession` | one user's data (§4) |
| server | `StringFormatterException extends Exception` | an error with a `StatusCode` |
| server | `Formatter` (interface) | `getName()`, `format(text)` |
| server | `TextFormatter` (abstract) | parent of the 5 text styles |
| server | `IdentifierFormatter` (abstract) | parent of the 6 identifier styles, uses `WordSplitter` |
| server | 11 formatter classes | `UpperFormatter`, `LowerFormatter`, `TitleFormatter`, `SentenceFormatter`, `ToggleFormatter`, `CamelFormatter`, `PascalFormatter`, `SnakeFormatter`, `ConstantFormatter`, `KebabFormatter`, `DotFormatter` |
| server | `WordSplitter` | splits text into words (§5.2) |
| server | `FormatterList` | `HashMap<String, Formatter>` of all 11; find one by name; sorted list of names |
| server | `StyleDetector` | `DETECT` rules (§5.4) |
| client | `StringFormatterClient extends Client` | `applyLogic`: HELLO, then read commands in a loop |
| client | `ClientMain` | `main`: read config, start client |
| client | `ErrorPrinter` | turns an error message into a friendly line with a hint |
| (top) | `Driver` | starts server + client together for demos |
| test | `StringFormatterServerTest extends ServerTest` | JUnit tests |

---

## 10. Notes for the test engineer

- `@BeforeAll`: `startServer(new StringFormatterServer());`
- `ServerTest` gives **one** `channel` for the whole test class, so all tests in a class share **one session**. Two ways to deal with this:
  1. **Story tests:** use `@TestMethodOrder(MethodOrderer.OrderAnnotation.class)` and `@Order(1)`, `@Order(2)`… to follow §6 step by step.
  2. **Fresh tests:** for tests that need a brand-new user (e.g. "FORMAT before HELLO gives 401"), make a new connection inside the test:
     ```java
     Socket socket = new Socket((String) null, Server.DEFAULT_PORT);
     DataChannel fresh = new DataChannel("test", socket);
     ```
- Checking an error:
  ```java
  ErrorReportException e = assertThrows(ErrorReportException.class, () -> channel.receiveString());
  assertEquals(StatusCode.UNKNOWN_STYLE, StatusCode.fromErrorMessage(e.getMessage()));
  ```
- Wrong type: copy `testWrongType` from `StarterServerTest`.
- Aim to cover: every command, every error code in §3.3, all 11 styles using the tables in §5, and the §6 story.

---

## 11. How the design meets the marking criteria (good practice)

| Good practice | Where it is used |
|---|---|
| Extending the framework | `StringFormatterServer extends Server`, `StringFormatterClient extends Client`, test `extends ServerTest` |
| Interface | `Formatter` |
| Inheritance hierarchy | `Formatter` → `TextFormatter` / `IdentifierFormatter` → 11 small classes; `StringFormatterException extends Exception` |
| Abstraction | abstract methods `transform()` and `joinWords()` |
| Encapsulation | all fields `private`, with getters and methods to change them |
| Exception handling | own exception class with a `StatusCode`; caught in one place in the server loop and sent as an error message; the server never crashes |
| Collections | `ArrayList` (words, history), `Stack` (undo), `HashMap` (formatters, style counts) |
| Sorting / searching | `STYLES` list sorted with `Collections.sort`; formatter found by name in a `HashMap` |
| Efficiency | word splitting goes through the text once (O(n)); `HashMap` lookup is fast (O(1)) |
| Reuse | one `WordSplitter` used by 6 styles; `shared` package used by server, client and tests |
| Java conventions + JavaDoc | class names `LikeThis`, methods `likeThis`, constants `LIKE_THIS`, JavaDoc on public classes and methods |
| Version control | separate branch per role, Pull Requests reviewed by the team manager |

---

## 12. Who does what (RACI)

R = does it, A = responsible for it being right, C = asked for input, I = kept informed

| Item | Architect | Server | Client | Tester |
|---|---|---|---|---|
| This specification | **R/A** | C | C | C |
| Shared package + config files | **R/A** | C | C | C |
| Server code | C | **R/A** | I | C |
| Client code | C | I | **R/A** | I |
| JUnit tests | C | C | I | **R/A** |
| UML (kept up to date) | **R/A** | C | C | I |
| Code reviews | **R/A** | C | C | C |
| User Acceptance Testing | **R/A** | C | C | C |
| Merging into `main` | **A** | R | R | R |

---

## 13. Change log

| Version | Date | Change |
|---|---|---|
| 0.1 | 04/12/2026 | First draft |
| 0.2 | 04/12/2026 | Changed to use the SSD Comms Framework's typed messages |
| 1.0 | 04/12/2026 | Simplified the class design (switch in server, single exception class, `Stack`/`ArrayList`/`HashMap`); simpler STATS reply; added `ConfigReader` |
