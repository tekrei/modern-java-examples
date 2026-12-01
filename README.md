# modern-java-examples

**Modern Java Examples** — A modular collection of 16 self-contained Java 25 example applications managed with a single Maven reactor POM.

[![Java CI](https://github.com/tekrei/modern-java-examples/actions/workflows/ci.yml/badge.svg)](https://github.com/tekrei/modern-java-examples/actions/workflows/ci.yml)
[![Java 25](https://img.shields.io/badge/Java-25-orange.svg)](https://openjdk.org/projects/jdk/25/)
[![Maven](https://img.shields.io/badge/Maven-3.9+-red.svg)](https://maven.apache.org/)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](https://www.gnu.org/licenses/gpl-3.0)

The repository covers desktop GUI development (Swing and Java 3D), networking (Sockets and RMI), JDBC and SQLite, XML and JSON processing, reflection, image processing, multithreading, minimax AI, and stable Java 25 language/API features.

> Originally written between 2005 and 2009, expanded and modernized in 2026 as a Java 25, 16-module Maven workspace.

---

## Repository Structure

```text
modern-java-examples/
├── .github/
│   ├── dependabot.yml          # Weekly Maven & GitHub Actions updates
│   └── workflows/ci.yml        # Maven verification & CodeQL CI
├── pom.xml                     # Unified Java 25 Maven reactor configuration
├── README.md
├── CHANGELOG.md
├── LICENSE
├── one-operation/              # Genetic-algorithm arithmetic game
├── chat/                       # Socket chat client/server
├── currency-reader/            # XML currency exchange reader
├── db2pojo/                    # Database-to-POJO generator
├── dsrmi/                      # Distributed RMI example
├── java-25-features/           # Stable Java 25 language and API examples
├── java3d-examples/            # Java 3D scenes and demos
├── jdbc/                       # JDBC and SQLite example
├── jdip/                       # Digital image-processing application
├── notepad/                    # Minimal Swing text editor
├── online-translator/          # HTTP-based translator example
├── reflection/                 # Java Reflection API examples
├── simple-browser/             # Swing browser with SQLite bookmarks
├── socket-calculator/          # TCP calculator client/server
├── thread-sync/                # Producer/consumer synchronization
└── tic-tac-toe/                # Tic-Tac-Toe with minimax AI
```

---

## Projects Overview

| Directory | Main Class | Description |
| :--- | :--- | :--- |
| [`one-operation/`](./one-operation) | `oneoperation.Main` | Educational implementation of the arithmetic game using genetic algorithms. |
| [`chat/`](./chat) | `chat.Main` | Multi-user chat implementation using sockets. |
| [`currency-reader/`](./currency-reader) | `currencyreader.Main` | XML reading and currency parsing example. |
| [`db2pojo/`](./db2pojo) | `db2pojo.Db2Pojo` | Swing tool that generates POJO classes from database metadata. |
| [`dsrmi/`](./dsrmi) | `dsrmi.client.ClientFrame` | Java RMI distributed information retrieval example with Jackson XML. |
| [`java-25-features/`](./java-25-features) | `features.ModuleImportExample` | Module imports, scoped values, flexible constructor bodies, and compact source files. |
| [`java3d-examples/`](./java3d-examples) | `j3d.DisplayFrame` | Java 3D scenes, animation, textures, lighting, and object loading. |
| [`jdbc/`](./jdbc) | `jdbc.Main` | JDBC connection and SQLite data-access example. |
| [`jdip/`](./jdip) | `jdip.MainWindow` | Digital image-processing application with reusable filters. |
| [`notepad/`](./notepad) | `notepad.Main` | Small Swing text editor. |
| [`online-translator/`](./online-translator) | `translator.Main` | HTTP translator example using Apache HttpComponents and jsoup. |
| [`reflection/`](./reflection) | `reflector.Main` | Java Reflection API class inspection example. |
| [`simple-browser/`](./simple-browser) | `browser.Main` | Browser UI backed by an SQLite bookmark database. |
| [`socket-calculator/`](./socket-calculator) | `socketcalculator.Client` | Calculator implemented with a TCP client/server protocol. |
| [`thread-sync/`](./thread-sync) | `ds.Main` | Thread synchronization with producer, consumer, and shared-silo examples. |
| [`tic-tac-toe/`](./tic-tac-toe) | `xox.Main` | Tic-Tac-Toe Swing application with minimax AI. |

### Running an example

Build the executable jars once from the repository root:

```bash
mvn -B clean package
```

Then use the module-specific command below. Each row describes the expected first result:

| Module | Command | Expected result |
| :--- | :--- | :--- |
| `one-operation` | `java -jar one-operation/target/one-operation-2.1.0-jar-with-dependencies.jar` | Starts the arithmetic game. |
| `chat` | `java -jar chat/target/chat-2.1.0-jar-with-dependencies.jar` | Opens the chat application. |
| `currency-reader` | `java -jar currency-reader/target/currency-reader-2.1.0-jar-with-dependencies.jar` | Loads and displays current currency values; internet access is required. |
| `db2pojo` | `java -jar db2pojo/target/db2pojo-2.1.0-jar-with-dependencies.jar` | Opens the database-to-POJO generator. |
| `dsrmi` | `java -jar dsrmi/target/dsrmi-2.1.0-jar-with-dependencies.jar` | Starts the RMI client; an RMI service must be available. |
| `java-25-features` | `java -jar java-25-features/target/java-25-features-2.1.0-jar-with-dependencies.jar` | Prints a summary of stable Java 25 features. |
| `java3d-examples` | `java -jar java3d-examples/target/java3d-examples-2.1.0-jar-with-dependencies.jar` | Opens a Java 3D demo; platform-specific native libraries may be required. |
| `jdbc` | `java -jar jdbc/target/jdbc-2.1.0-jar-with-dependencies.jar` | Starts the JDBC example. |
| `jdip` | `java -jar jdip/target/jdip-2.1.0-jar-with-dependencies.jar` | Opens the image-processing application. |
| `notepad` | `java -jar notepad/target/notepad-2.1.0-jar-with-dependencies.jar` | Opens the text editor. |
| `online-translator` | `java -jar online-translator/target/online-translator-2.1.0-jar-with-dependencies.jar` | Opens the translator; provider requests require internet access. |
| `reflection` | `java -jar reflection/target/reflection-2.1.0-jar-with-dependencies.jar` | Starts the reflection example. |
| `simple-browser` | `java -jar simple-browser/target/simple-browser-2.1.0-jar-with-dependencies.jar` | Opens the browser with local SQLite bookmarks. |
| `socket-calculator` | `java -jar socket-calculator/target/socket-calculator-2.1.0-jar-with-dependencies.jar` | Starts the calculator client; start its server first. |
| `thread-sync` | `java -jar thread-sync/target/thread-sync-2.1.0-jar-with-dependencies.jar` | Runs the producer-consumer synchronization demo. |
| `tic-tac-toe` | `java -jar tic-tac-toe/target/tic-tac-toe-2.1.0-jar-with-dependencies.jar` | Opens the Tic-Tac-Toe game. |

Java 25 feature module output:

```bash
java -jar java-25-features/target/java-25-features-2.1.0-jar-with-dependencies.jar
```

```text
Java 25 stable features: module imports, Scoped Values, flexible constructor bodies
```

The compact source-file example can also be launched directly with Java 25:

```bash
java java-25-features/src/main/java/CompactHello.java
```

```text
Java 25: compact source files, instance main methods
```

---

## Requirements

- JDK 25
- Maven 3.9 or newer

Verify the local toolchain:

```bash
java -version
mvn -version
```

---

## Quick Start

Build and verify every module from the repository root:

```bash
git clone https://github.com/tekrei/modern-java-examples.git
cd modern-java-examples
mvn clean verify
```

Build one module:

```bash
mvn -pl tic-tac-toe -am clean package
```

Run the unit tests:

```bash
mvn test
mvn -pl one-operation test
```

All 16 modules include JUnit Jupiter test sources covering public APIs or isolated, testable example behavior.

Run a packaged application:

```bash
java -jar tic-tac-toe/target/tic-tac-toe-2.1.0-jar-with-dependencies.jar
java -jar currency-reader/target/currency-reader-2.1.0-jar-with-dependencies.jar
java -jar notepad/target/notepad-2.1.0-jar-with-dependencies.jar
```

If a module jar is not standalone, run its main class directly:

```bash
mvn -pl tic-tac-toe -Dexec.mainClass=xox.Main exec:java
```

---

## Maven Reactor

The root [pom.xml](./pom.xml) is the parent POM and Maven reactor. Child modules inherit Java 25 compilation, JUnit Jupiter test support, Surefire, and assembly configuration.

```bash
mvn clean compile
mvn test
mvn clean verify
mvn -pl dsrmi -am clean package
```

Dependency updates are available directly through the root POM:

```bash
mvn versions:display-dependency-updates
mvn versions:display-plugin-updates
```

Apply only after reviewing the report:

```bash
mvn versions:use-latest-releases -DallowSnapshots=false -DgenerateBackupPoms=false
```

---

## CI & Security

- **Dependabot:** Weekly Maven dependency and GitHub Actions updates.
- **Java CI:** Builds and verifies all modules on JDK 25.
- **CodeQL:** Performs Java security analysis for pushes, pull requests, and weekly scans, using an explicitly configured JDK 25.

---

## Changelog

See [CHANGELOG.md](./CHANGELOG.md) for the version history.

---

## License

This project is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License v3.0 or later. See [LICENSE](./LICENSE) for details.
