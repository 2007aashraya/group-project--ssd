# SSD Comms Framework

### Extend this project to build your Team based Application ###

#### Each team should share a single repository (see workflow below).

---

#### Update this README with your team and application details<br> (then commit back to the `main` branch)


## TEAM NAME: <_insert team name_>

| **Team Member** | **Student ID** | **Team Role**  | **Contribution Branches** |
|:---------------:|:--------------:|:---------------|:--------------------------|
|   <_name 1_>    |    <_ID_1_>    | <_role_1_>     | <_branch_name(s)_>        |
|   <_name 2_>    |    <_ID_2_>    | <_role_2_>     | <_branch_name(s)_>        |
|   <_name 3_>    |    <_ID_3_>    | <_role_3_>     | <_branch_name(s)_>        |
|   <_name 4_>    |    <_ID_4_>    | <_role_4_>     | <_branch_name(s)_>        |
|                 |                |                |


## APPLICATION NAME : String Formatter

### Application Description :

A client–server text formatting utility built on the SSD Comms Framework. The client sends text (typed or from a file) with a formatting instruction, and the server converts it, e.g. to UPPERCASE, snake_case or camelCase, then returns the result.

Requirements and progress are tracked in [docs/PROJECT_REQUIREMENTS.md](docs/PROJECT_REQUIREMENTS.md).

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
|  **App Specific Source example :**    NATO phonetic alphabet   |   https://en.wikipedia.org/wiki/NATO_phonetic_alphabet    | 
| **App Specific Source example :**    Polar distance Calculator |  https://calculator.academy/polar-distance-calculator/ |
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