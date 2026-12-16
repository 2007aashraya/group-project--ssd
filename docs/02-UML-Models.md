# String Formatter: UML Models

| | |
|---|---|
| **Written by** | System Architect |
| **Version** | 1.1 (matches the final code, checked 16/12/2026; see §8). Version 1.0 was the design plan and is kept in the Git history. |

> The brief says the UML must match the **final** code. These diagrams are the plan. When the server and client are finished, compare each class with the real code, fix any differences, and commit the updated file, so Git shows both the plan and the final version.
>
> The diagrams are written in **Mermaid** and show up as pictures automatically on GitHub. To get an image for slides, paste a diagram into <https://mermaid.live> and download it as PNG. IntelliJ can also draw class diagrams from code (right-click a package → Diagrams → Show Diagram), which is useful for comparing.
>
> `«framework»` marks classes from the `App` package, which we don't change.
> UML symbols: `+` public, `-` private, `#` protected, *italic / `*`* abstract, `$` static.

---

## 1. Package diagram

```mermaid
flowchart TB
    subgraph App["App «framework»"]
        A1[Application, Server, Client, DataChannel,<br/>ProtocolViolationException, ErrorReportException]
    end
    subgraph SF["StringFormatterApp"]
        shared["shared<br/>Command, StatusCode, Protocol, ConfigReader"]
        server["server"]
        client["client"]
        driver["Driver"]
    end
    subgraph TEST["src/test: StringFormatterApp"]
        tests["StringFormatterServerTest"]
    end
    server --> shared
    client --> shared
    tests --> shared
    server --> App
    client --> App
    tests --> App
    driver --> server
    driver --> client
```

---

## 2. Framework classes we use

```mermaid
classDiagram
    direction LR
    class Application {
        <<abstract, framework>>
        +DEFAULT_PORT : int = 2048
        #outputln(String msg) void
        #outputPrompt() void
        +applyLogic(DataChannel channel)* void
    }
    class Server {
        <<abstract, framework>>
        +start(int port, boolean async) Server
        +stop() void
    }
    class Client {
        <<framework>>
        +start(String host, int port) void
    }
    class DataChannel {
        <<framework>>
        +sendString(String s) void
        +sendInt(int i) void
        +sendEnum(Enum e) void
        +sendData(InputStream in, int bytes) int
        +sendErrorMessage(String msg) void
        +receiveString() String
        +receiveInt() int
        +receiveEnum(Class c) Enum
        +receiveData(OutputStream out) int
    }
    class ServerTest {
        <<abstract, framework>>
        #channel : DataChannel$
        #startServer(Server s)$ void
    }
    Application <|-- Server
    Application <|-- Client
    Application ..> DataChannel
    ServerTest --> DataChannel
```

---

## 3. Shared package (written by the Architect: done)

```mermaid
classDiagram
    direction LR
    class Command {
        <<enumeration>>
        HELLO
        STYLES
        FORMAT
        DETECT
        LOAD
        LOADFILE
        APPLY
        UNDO
        SHOW
        HISTORY
        STATS
        BYE
        -needsHello : boolean
        +needsHello() boolean
    }
    class StatusCode {
        <<enumeration>>
        BAD_REQUEST
        HELLO_REQUIRED
        ALREADY_STARTED
        EMPTY_BUFFER
        NOTHING_TO_UNDO
        TEXT_TOO_LONG
        UNKNOWN_STYLE
        NO_WORDS
        SERVER_ERROR
        -number : int
        +getNumber() int
        +toErrorMessage(String detail) String
        +fromErrorMessage(String message)$ StatusCode
        +getDetail(String message)$ String
    }
    class Protocol {
        +DEFAULT_HOST : String$
        +DEFAULT_PORT : int$
        +DEFAULT_MAX_TEXT_LENGTH : int$
        +DEFAULT_MAX_HISTORY : int$
        +DEFAULT_NAME : String$
        +WELCOME : String$
        +GOODBYE : String$
        +NONE : String$
        +MIXED : String$
        +SERVER_CONFIG_FILE : String$
        +CLIENT_CONFIG_FILE : String$
    }
    class ConfigReader {
        -properties : Properties
        +ConfigReader(String fileName)
        +getString(String key, String defaultValue) String
        +getInt(String key, int defaultValue) int
    }
```

---

## 4. Server: formatters (interface + inheritance)

```mermaid
classDiagram
    direction TB
    class Formatter {
        <<interface>>
        +getName() String
        +format(String text) String
    }
    class TextFormatter {
        <<abstract>>
        +format(String text) String
        #transform(String text)* String
    }
    class IdentifierFormatter {
        <<abstract>>
        +format(String text) String
        #joinWords(ArrayList~String~ words)* String
        #capitalise(String word) String
        #joinWithSeparator(ArrayList~String~ words, String separator) String
    }
    class UpperFormatter {
        +getName() String
        #transform(String text) String
    }
    class LowerFormatter
    class TitleFormatter
    class SentenceFormatter
    class ToggleFormatter
    class CamelFormatter {
        +getName() String
        #joinWords(ArrayList~String~ words) String
    }
    class PascalFormatter
    class SnakeFormatter
    class ConstantFormatter
    class KebabFormatter
    class DotFormatter

    class WordSplitter {
        +split(String text)$ ArrayList~String~
    }
    class FormatterList {
        -formatters : HashMap~String, Formatter~
        +FormatterList()
        -add(Formatter f) void
        +find(String name) Formatter
        +getSortedNames() ArrayList~String~
    }
    class StyleDetector {
        -formatters : FormatterList
        +StyleDetector(FormatterList formatters)
        +detect(String text) String
        -detectWithSpaces(String text) String
        -detectWithoutSpaces(String text) String
        -hasLetter(String text) boolean
    }

    Formatter <|.. TextFormatter
    Formatter <|.. IdentifierFormatter
    TextFormatter <|-- UpperFormatter
    TextFormatter <|-- LowerFormatter
    TextFormatter <|-- TitleFormatter
    TextFormatter <|-- SentenceFormatter
    TextFormatter <|-- ToggleFormatter
    IdentifierFormatter <|-- CamelFormatter
    IdentifierFormatter <|-- PascalFormatter
    IdentifierFormatter <|-- SnakeFormatter
    IdentifierFormatter <|-- ConstantFormatter
    IdentifierFormatter <|-- KebabFormatter
    IdentifierFormatter <|-- DotFormatter
    IdentifierFormatter ..> WordSplitter : uses
    FormatterList o-- "11" Formatter
    StyleDetector --> FormatterList
```

How it works:
- `TextFormatter.format(text)` trims the text, then calls `transform(text)`, which each child class writes.
- `IdentifierFormatter.format(text)` trims the text, calls `WordSplitter.split(text)`, throws `StringFormatterException(NO_WORDS, …)` if the list is empty, then calls `joinWords(words)`, which each child class writes.
- `FormatterList.find(name)` returns the formatter or throws `StringFormatterException(UNKNOWN_STYLE, …)`.
- **Why it's designed this way:** to add a new style you only write one small class and add it to `FormatterList`. Nothing else changes. The 6 identifier styles share `WordSplitter` instead of repeating code.

---

## 5. Server: main classes

```mermaid
classDiagram
    direction TB
    class Server {
        <<framework>>
    }
    class StringFormatterServer {
        -maxTextLength : int
        -maxHistory : int
        -formatters : FormatterList
        -detector : StyleDetector
        +StringFormatterServer()
        +StringFormatterServer(int maxTextLength, int maxHistory)
        +applyLogic(DataChannel channel) void
        -handleHello(DataChannel channel, ClientSession session) void
        -handleStyles(DataChannel channel, ClientSession session) void
        -handleFormat(DataChannel channel, ClientSession session) void
        -handleDetect(DataChannel channel, ClientSession session) void
        -handleLoad(DataChannel channel, ClientSession session) void
        -handleLoadFile(DataChannel channel, ClientSession session) void
        -handleApply(DataChannel channel, ClientSession session) void
        -handleUndo(DataChannel channel, ClientSession session) void
        -handleShow(DataChannel channel, ClientSession session) void
        -handleHistory(DataChannel channel, ClientSession session) void
        -handleStats(DataChannel channel, ClientSession session) void
        -handleCommand(Command command, DataChannel channel, ClientSession session) boolean
        -loadText(DataChannel channel, ClientSession session, String text, String command) void
        -checkStarted(ClientSession session) void
        -checkText(String text) void
        -checkBuffer(ClientSession session) void
    }
    class ServerMain {
        +main(String[] args)$ void
    }
    class ClientSession {
        -started : boolean
        -clientName : String
        -buffer : String
        -undoList : Stack~String~
        -history : ArrayList~String~
        -historyCounter : int
        -styleCounts : HashMap~String, Integer~
        -requestCount : int
        -formatCount : int
        -maxHistory : int
        +ClientSession(int maxHistory)
        +start(String name) void
        +isStarted() boolean
        +getClientName() String
        +load(String text) void
        +hasBuffer() boolean
        +getBuffer() String
        +applyResult(String newText) void
        +canUndo() boolean
        +undo() String
        +addHistory(String entry) void
        +getHistory() ArrayList~String~
        +countStyle(String style) void
        +getMostUsedStyle() String
        +countRequest() void
        +getRequestCount() int
        +getFormatCount() int
    }
    class StringFormatterException {
        -status : StatusCode
        +StringFormatterException(StatusCode status, String detail)
        +getStatus() StatusCode
    }
    class Exception

    Server <|-- StringFormatterServer
    ServerMain ..> StringFormatterServer : creates
    StringFormatterServer ..> ClientSession : new one for each client
    StringFormatterServer --> FormatterList
    StringFormatterServer --> StyleDetector
    StringFormatterServer ..> StringFormatterException : catches
    Exception <|-- StringFormatterException
```

**Server loop (simple version for the server programmer):**
```java
public void applyLogic(DataChannel channel) throws IOException, ErrorReportException {
    ClientSession session = new ClientSession(maxHistory);   // Rule 2: one per client
    boolean running = true;
    while (running) {
        try {
            Command command = channel.receiveEnum(Command.class);
            session.countRequest();
            try {
                switch (command) {
                    case HELLO:  handleHello(channel, session);  break;
                    case FORMAT: handleFormat(channel, session); break;
                    // ... one case per command ...
                    case BYE:
                        channel.sendString(Protocol.GOODBYE);
                        running = false;
                        break;
                }
            } catch (StringFormatterException e) {
                channel.sendErrorMessage(e.getStatus().toErrorMessage(e.getMessage()));
            } catch (RuntimeException e) {
                channel.sendErrorMessage(StatusCode.SERVER_ERROR.toErrorMessage("Internal error"));
            }
        } catch (ProtocolViolationException e) {
            outputln(e.getMessage());   // wrong message type; the framework already told the client
        }
    }
}
```

**Example handler showing Rule 1 (read everything first):**
```java
private void handleFormat(DataChannel channel, ClientSession session)
        throws IOException, ProtocolViolationException, ErrorReportException, StringFormatterException {
    String style = channel.receiveString("style");   // 1. read ALL parameters
    String text = channel.receiveString("text");
    checkStarted(session);                           // 2. then check (401)
    checkText(text);                                 //    400, 413
    Formatter formatter = formatters.find(style);    //    422
    String result = formatter.format(text);          //    424
    session.countStyle(formatter.getName());         // 3. update the session
    session.addHistory("FORMAT " + formatter.getName());
    channel.sendString(result);                      // 4. reply
}
```

---

## 6. Client

```mermaid
classDiagram
    direction TB
    class Client {
        <<framework>>
    }
    class StringFormatterClient {
        -name : String
        -lastResult : String
        -scanner : Scanner
        +StringFormatterClient(String name)
        +applyLogic(DataChannel channel) void
        -sayHello(DataChannel channel) void
        -runCommand(String line, DataChannel channel) boolean
        -sendFormat(String rest, DataChannel channel) void
        -sendDetect(String text, DataChannel channel) void
        -sendLoad(String text, DataChannel channel) void
        -sendLoadFile(String fileName, DataChannel channel) void
        -sendApply(String style, DataChannel channel) void
        -sendStats(DataChannel channel) void
        -sendBye(DataChannel channel) void
        -showList(DataChannel channel) void
        -showResult(String result) void
        -saveResult(String fileName) void
        -printHelp() void
    }
    class ClientMain {
        +main(String[] args)$ void
    }
    class ErrorPrinter {
        -ErrorPrinter()
        +describe(String errorMessage)$ String
        -hintFor(StatusCode code)$ String
    }
    Client <|-- StringFormatterClient
    ClientMain ..> StringFormatterClient : creates
    StringFormatterClient ..> ErrorPrinter : uses
    StringFormatterClient ..> Command : uses
```

`runCommand` splits the line with `line.split(" ", 2)` into command word and rest, then uses a `switch` on the command word. It returns `false` after `quit` so the loop ends.

---

## 7. Sequence diagrams

### 7.1 A FORMAT request

```mermaid
sequenceDiagram
    actor User
    participant C as StringFormatterClient
    participant S as StringFormatterServer
    participant F as FormatterList
    participant Ses as ClientSession

    User->>C: format snake Hello World
    C->>S: sendEnum(FORMAT)
    C->>S: sendString("snake")
    C->>S: sendString("Hello World")
    S->>S: handleFormat: read style and text first
    S->>Ses: isStarted()?
    Ses-->>S: true
    S->>F: find("SNAKE")
    F-->>S: SnakeFormatter
    S->>S: format("Hello World") = "hello_world"
    S->>Ses: countStyle("SNAKE"), addHistory("FORMAT SNAKE")
    S-->>C: sendString("hello_world")
    C-->>User: hello_world
```

### 7.2 An error: APPLY before LOAD

```mermaid
sequenceDiagram
    actor User
    participant C as StringFormatterClient
    participant S as StringFormatterServer
    participant Ses as ClientSession
    User->>C: apply camel
    C->>S: sendEnum(APPLY), sendString("camel")
    S->>Ses: hasBuffer()?
    Ses-->>S: false
    S->>S: throw StringFormatterException(EMPTY_BUFFER)
    S-->>C: sendErrorMessage("409 EMPTY_BUFFER: Nothing loaded - use LOAD first")
    C->>C: receiveString() throws ErrorReportException
    C-->>User: [ERROR 409] Nothing loaded - use LOAD first (Use load first)
```

### 7.3 LOADFILE (sending a file)

```mermaid
sequenceDiagram
    actor User
    participant C as StringFormatterClient
    participant S as StringFormatterServer
    participant Ses as ClientSession
    User->>C: loadfile input.txt
    C->>C: file exists? (if not: "File not found", send nothing)
    C->>S: sendEnum(LOADFILE)
    C->>S: sendData(file bytes)
    S->>S: receiveData into ByteArrayOutputStream, make UTF-8 String
    S->>S: check length (413)
    S->>Ses: load(text), addHistory("LOADFILE")
    S-->>C: sendInt(number of characters)
    C-->>User: Loaded 120 characters from input.txt
```

### 7.4 Undo

```mermaid
sequenceDiagram
    participant C as Client
    participant S as Server
    participant Ses as ClientSession
    C->>S: LOAD "user account id"
    S->>Ses: load() (undo list emptied)
    S-->>C: INT(15)
    C->>S: APPLY "PASCAL"
    S->>Ses: applyResult("UserAccountId") (old text pushed on undo list)
    S-->>C: "UserAccountId"
    C->>S: UNDO
    S->>Ses: canUndo()? yes, undo() pops
    S-->>C: "user account id"
    C->>S: UNDO
    S->>Ses: canUndo()? no
    S-->>C: ERROR 410 NOTHING_TO_UNDO
```

---

## 8. Final-week checklist: does the UML match the code?

| Class | Planned | In the code? | Differences found | UML fixed? |
|---|---|---|---|---|
| Command, StatusCode, Protocol, ConfigReader | ✓ | ✓ | none | ✓ |
| Formatter, TextFormatter, IdentifierFormatter | ✓ | ✓ | `IdentifierFormatter` has an extra helper `joinWithSeparator` (used by SNAKE, CONSTANT, KEBAB, DOT) | ✓ |
| 11 formatter classes | ✓ | ✓ | none | ✓ |
| WordSplitter, FormatterList, StyleDetector | ✓ | ✓ | `StyleDetector` split into private helpers; `detect` can throw `StringFormatterException` because it reuses `FormatterList.find` | ✓ |
| StringFormatterServer, ServerMain | ✓ | ✓ | extra private helpers `handleCommand`, `loadText` (shared by LOAD and LOADFILE), `checkBuffer` | ✓ |
| ClientSession | ✓ | ✓ | extra `getClientName()` | ✓ |
| StringFormatterException | ✓ | ✓ | none | ✓ |
| StringFormatterClient, ClientMain, ErrorPrinter | ✓ | ✓ | one private `sendX`/`showX` helper per command; private constructor on `ErrorPrinter` | ✓ |
| Driver | ✓ | ✓ | none | ✓ |
| StringFormatterServerTest | – | ✓ | added with `FormatterTest` (unit tests); not part of the class model | n/a |

**Result (16/12/2026):** every planned class exists with the planned name, package and parent class. The only differences are extra private helper methods, which are now in the diagrams above.
