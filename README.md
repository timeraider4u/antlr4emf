# antlr4emf

[![Build](https://github.com/timeraider4u/antlr4emf/actions/workflows/build.yml/badge.svg?branch=main)](https://github.com/timeraider4u/antlr4emf/actions/workflows/build.yml?query=branch%3Amain)
[![Coverage](https://codecov.io/gh/timeraider4u/antlr4emf/branch/main/graph/badge.svg)](https://codecov.io/gh/timeraider4u/antlr4emf)
[![Java code style: google-java-format](https://img.shields.io/badge/java%20code%20style-google--java--format-blue)](https://github.com/google/google-java-format)
[![Java checks: Checkstyle](https://img.shields.io/badge/java%20checks-checkstyle-blue)](https://checkstyle.org)
[![Java checks: Error Prone](https://img.shields.io/badge/java%20checks-error%20prone-blue)](https://errorprone.info)

`antlr4emf` turns an ANTLR 4 grammar into an EMF metamodel and a parser that
returns EMF models. The goal: apply one Gradle plugin to a module with a `.g4`
grammar and get an `.ecore` metamodel, its EMF classes and a parser that fills
them. The grammar is the only required input and stays unedited; Eclipse is not
needed.

## Status

Work has started again after the 2017 proposal. The build is set up; no
generator code exists yet.

The 2017 proposal, the ANTLR 4.5.4 snapshot and the original scripts are kept
on the `legacy` branch and tag.

## Modules

| Folder | Contents | Used |
| --- | --- | --- |
| `antlr4emf-generator/` | Turns a `.g4` grammar into an `.ecore` metamodel and its EMF classes | During the build |
| `antlr4emf-runtime/` | Turns a parsed file into an EMF model; saves and loads models as XMI | When the application runs |
| `antlr4emf-testing/` | Runs the test suites of a language | In tests |
| `antlr4emf-gradle-plugin/` | The Gradle plugin `io.github.timeraider4u.antlr4emf`, which connects the other three; a build of its own | During the build |
| `testing/` | The test grammars from 2017; `testing/corner-cases/` describes the wanted metamodels | |

The generator's tests record which alternative ANTLR reports as matched
(`AltNumberTest`), for repeated groups and left recursion too.

## Build

Any Java 17 or newer starts the build. Gradle downloads Java 25 if it is missing.

```sh
./gradlew build                     # compile, check and test every module
./gradlew testCodeCoverageReport    # one coverage report for all modules
./gradlew spotlessApply             # format the Java code
```

The build also checks the code: Error Prone while compiling, formatting with
Spotless and google-java-format (Google style), and size and complexity limits
with Checkstyle. Coverage reports land in `*/build/reports/jacoco/`;
`testCodeCoverageReport` writes one report for all modules to
`build/reports/jacoco/testCodeCoverageReport/`.

## Conventions

- **At most 400 lines per code file.** It is a target to split files by, not a
  count to squeeze into: a file that grows past it is split along its parts.
  `./gradlew build` checks it for every code file (Java, Kotlin, Gradle scripts,
  grammars), and Checkstyle checks it again for Java. The few exceptions, such as
  grammars copied unchanged from elsewhere, are listed with their reason in
  `config/file-length-exceptions.txt`. Every line counts, blank lines and
  comments too: GitHub folds a long new file in a pull request, so it takes a
  click to review.
- Methods of at most 60 lines and a cyclomatic complexity of at most 15, and at
  most 7 parameters (Checkstyle).
- Every dependency version is in `gradle/libs.versions.toml`. Renovate keeps
  them up to date; updates of ANTLR and EMF are reviewed by hand.

## Licence

MIT, see `LICENSE`. `testing/complex-example/C.g4` keeps its own BSD licence,
see `THIRD-PARTY-NOTICES.md`.
