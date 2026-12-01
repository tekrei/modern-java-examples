# Changelog

All notable changes to the **Modern Java Examples** project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

---

## [2.5.0] - 2026-12-01

### Added
- Added a LAN whiteboard with a Swing canvas, bounded TCP messages, and virtual-thread client handling.
- Added protocol validation and loopback integration tests.

### Changed
- Bumped the shared Maven revision to 2.5.0.

---

## [2.4.0] - 2026-12-01

### Added
- Added a read-only file integrity scanner with SHA-256 duplicate detection and virtual-thread hashing.
- Added tests confirming duplicate detection, progress reporting, and that scanned files are not modified.

### Changed
- Bumped the shared Maven revision to 2.4.0.

---

## [2.3.0] - 2026-12-01

### Added
- Added an RSS/Atom reader with persisted subscriptions, secure XML parsing, and virtual-thread refreshes.
- Added offline parser and subscription-store tests for the RSS/Atom reader.

### Changed
- Bumped the shared Maven revision to 2.3.0.

---

## [2.2.0] - 2026-12-01

### Added
- Added a local-first Markdown knowledge base with a Swing editor, file-backed notes, live search, and modified-time metadata.

### Changed
- Centralized the release version in the root POM's `${revision}` property.
- Added Maven `exec:java` run commands so README instructions do not hardcode versioned jar filenames.
- Expanded the workspace documentation to cover all 17 modules.

---

## [2.1.0] - 2026-12-01

### Added
- Added a Java 25 feature module covering module imports, scoped values, flexible constructor bodies, and compact source files.
- Added focused tests for the Java 25 feature examples and documented how to build and run them.

### Changed
- Configured CodeQL builds to use JDK 25 explicitly.
- Updated JUnit Jupiter, Maven Compiler, Surefire, Versions, and Assembly plugin versions.
- Kept jsoup at 1.24.1, newer than the 1.23.1 version proposed by the open Dependabot update.

---

## [2.0.0] - 2026-12-01

### Added
- **Java 25 Maven Reactor:** Converted the repository to a unified Maven parent POM and 15-module reactor.
- **English Module Directories:** Renamed the arithmetic game directory to `one-operation`.
- **JUnit 5 Unit Tests:** Added test sources to every example module, including public API and isolated behavior tests.
- **Java 25 Concurrency:** Updated network servers to use virtual threads and modern switch expressions.
- **Modern Maven Dependency Management:** Added Versions Maven Plugin targets for dependency and plugin update reports.
- **DSRMI Module:** Added the RMI and Jackson XML example to the root Maven build.
- **Automated CI:** Added Maven verification, JDK 25 setup, CodeQL analysis, and weekly scheduled builds.
- **Online Translator:** Added both Tureng and SesliSozluk as keyless providers over HTTPS.
- **Dependency Automation:** Added Dependabot configuration for Maven dependencies and GitHub Actions.
- **Documentation:** Reworked the root README and repository structure to match modern Java 25 usage.

### Changed
- Updated the parent POM coordinates and all child module parents to `net:modern-java-examples:2.0.0`.
- Standardized source directories and child Maven `artifactId` values as lowercase `kebab-case` while preserving Java package names.
- Set the Maven compiler release to Java 25 and removed obsolete preview/compiler flags.
- Updated the `xox` entry point to compile consistently with Java 25 and the existing Swing UI.
- Standardized build and run instructions for the complete Maven reactor.

### Fixed
- Restored a working root build that previously failed because child POMs referenced the retired `javaexamples:1.0` parent.

---

## [1.0.0] - 2009

### Added
- Initial collection of educational Java examples covering Swing, sockets, RMI, JDBC, reflection, XML, image processing, threads, and Java 3D.
