# modern-java-examples

**Modern Java Examples** — A modular collection of 15 self-contained Java 25 example applications managed with a single Maven reactor POM.

[![Java CI](https://github.com/tekrei/modern-java-examples/actions/workflows/ci.yml/badge.svg)](https://github.com/tekrei/modern-java-examples/actions/workflows/ci.yml)
[![Java 25](https://img.shields.io/badge/Java-25-orange.svg)](https://openjdk.org/projects/jdk/25/)
[![Maven](https://img.shields.io/badge/Maven-3.9+-red.svg)](https://maven.apache.org/)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](https://www.gnu.org/licenses/gpl-3.0)

The repository covers desktop GUI development (Swing and Java 3D), networking (Sockets and RMI), JDBC and SQLite, XML and JSON processing, reflection, image processing, multithreading, and minimax AI.

> Originally written between 2005 and 2009, expanded and modernized in 2026 as a Java 25, 15-module Maven workspace.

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

All 15 modules include JUnit 5 test sources covering public APIs or isolated, testable example behavior.

Run a packaged application:

```bash
java -jar tic-tac-toe/target/tic-tac-toe-2.0.0.jar
java -jar currency-reader/target/currency-reader-2.0.0.jar
java -jar notepad/target/notepad-2.0.0.jar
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
- **CodeQL:** Performs Java security analysis for pushes, pull requests, and weekly scans.

---

## Changelog

See [CHANGELOG.md](./CHANGELOG.md) for the version history.

---

## License

This project is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License v3.0 or later. See [LICENSE](./LICENSE) for details.
