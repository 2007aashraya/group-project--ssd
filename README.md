# SSD Comms Framework

### Extend this project to build your Team based Application ###

#### Each team should share a single repository (see workflow below).

---

#### Update this README with your team and application details<br> (then commit back to the `main` branch)


## TEAM NAME: <_insert team name_>

| **Team Member** | **Student ID** | **Team Role**  | **Contribution Branches** |
|:---------------:|:--------------:|:---------------|:--------------------------|
|   <_name 1_>    |    <_ID_1_>    | Team Manager / System Architect | `documentation` |
|   <_name 2_>    |    <_ID_2_>    | Server-Side Programmer | `server` |
|   <_name 3_>    |    <_ID_3_>    | Client-Side Programmer | `client` |
|   <_name 4_>    |    <_ID_4_>    | Automated Test Engineer | `testing` |
|                 |                |                |


## APPLICATION NAME : String Formatter

### Application Description :

A client/server application that converts text between different letter-case styles: UPPER, lower, Title, Sentence, tOGGLE, camelCase, PascalCase, snake_case, CONSTANT_CASE, kebab-case and dot.case. It can also detect which style some text is in.

The server keeps a separate session for each connected user. The user must say HELLO first, can load text (typed or from a file) into a working buffer, apply several styles one after another, undo changes, and view their history and statistics. The command-line client sends instructions to the server over the SSD Comms Framework and shows the results, or saves them to a file.

* Design documents: [docs/README.md](docs/README.md) (start with the [System Design Specification](docs/01-System-Design-Specification.md))
* Shared protocol classes: `src/main/java/StringFormatterApp/shared`
* Config files: `server.properties`, `client.properties`
* Requirements checklist (what is done, what is left): [docs/PROJECT_REQUIREMENTS.md](docs/PROJECT_REQUIREMENTS.md)

### How to run

Open the project in IntelliJ (it's a Maven project, Java 21), or use the command line from the project folder:

| What | How |
|---|---|
| Run all JUnit tests | `mvn test` (102 tests) |
| Start the server | run `StringFormatterApp.server.ServerMain` (reads `server.properties`) |
| Start a client | run `StringFormatterApp.client.ClientMain` (reads `client.properties`), then type `help` |
| Quick demo (server + client together) | run `StringFormatterApp.Driver` |

Example session:
```
> format snake Hello World
hello_world
> load user account id
Loaded 15 characters
> apply pascal
UserAccountId
> undo
user account id
> quit
GOODBYE
```

---

By submitting this work you are confirming that the work in this repo is your own, with all credit given to any sources of help.
Such sources might include software tools, internet tutorials/references, AI.

#### PLEASE FILL IN THE TABLE BELOW WITH ALL SOURCES ####
(sample entries provided)

|                           **Title**                            |   **Link / Ref**   |
|:--------------------------------------------------------------:|:------------------|
|                Tutorial: Get started with JUnit                |   https://www.jetbrains.com/help/idea/junit.html   |
|                         Socket Javadoc                         |  https://docs.oracle.com/javase/8/docs/api/java/net/Socket.html  |
|  stackoverflow - How to tell if a connection has been closed?  |  https://stackoverflow.com/questions/10240694/java-socket-api-how-to-tell-if-a-connection-has-been-closed   |
|                                                                |          |
|  **App Specific Source:** Naming conventions (camelCase, snake_case, kebab-case) | https://en.wikipedia.org/wiki/Naming_convention_(programming) |
|  **App Specific Source:** Java Properties class (config files) | https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Properties.html |
|  **App Specific Source:** Java regular expressions (DETECT rules) | https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/regex/Pattern.html |
|  **App Specific Source:** Mermaid diagrams (UML in docs) | https://mermaid.js.org/syntax/classDiagram.html |
|  **AI tool:** Claude (Anthropic), used to help draft the design documents and shared package, and to write the server, client and JUnit test code; commits made with its help carry a `Co-Authored-By: Claude` line | https://claude.ai |
|                                                                |      |

You are also confirming that you have read and understood the regulations relating to [academic honesty](https://www.leedsbeckett.ac.uk/student-information/academic-skills-and-advice/academic-honesty/).

---

## IMPORTANT: PLEASE READ

This repository contains the starting point for your team based application. 

You should begin by examining the classes provided to gain an initial understanding of the framework.

Within the `src` folder you will find the following two packages -

+ `App` - this contains the core supporting classes. You will typically not need to edit these classes.
+ `StarterApp` - this contains example classes that you will probably extend to build your application.


### Sample Applications

There are two sample applications, provided as separate branches within this repository. It is recommended you examine each of these in order to understand how to use the API of the framework. When you checkout these branches you should see a package containing the additional classes used to implement the application.

1. `ConversionApp` - an application for converting between metric and imperial values.
2. `FileStorageApp` - an application for remote storage of files.

To checkout a branch, either use the option in the IDE's git/vcs menu, or use the following at the command line -

`git checkout ConversionApp`

or

`git checkout FileStorageApp`

### Workflow

Since this is a team based project all members of a team should share a single repository, probably managed by the ***team manager***.

Given that each team member has a distinctive role, it would make sense for development work to be done on separate branches. For example, each team may create the following four branches -

1. `server` - would contain code for the _server_ component.
2. `client` - would contain code for the _client_ component.
3. `testing` - would contain code for the automated testing.
4. `documentation` - would contain designs, protocol specifications, evidence of code reviews etc.


These branches should periodically be merged into the `main` branch for testing and integration purposes. You may decide to issue pull requests for code review and merging under control of the ***team manager***.

It is important that meaningful messages are included during commits to your own development branch, since this will be something that is examined during marking of the work, and also something you may wish to show during your presentation.


---
### Please use the Discussion Forum on the VLE for questions. ###