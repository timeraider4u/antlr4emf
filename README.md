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

Work has started again after the 2017 proposal. The build is set up, and the
first language is written by hand (`example-dotconfig/`);
no generator code exists yet.

The 2017 proposal, the ANTLR 4.5.4 snapshot and the original scripts are kept
on the `legacy` branch and tag.

## Modules

The generator runs in the build, the runtime when files are parsed:

```mermaid
flowchart LR
  subgraph build["During the build, run by antlr4emf-gradle-plugin"]
    grammar[".g4 grammar<br/><small>unedited</small>"] --> generator["antlr4emf-generator<br/><small>applies the mapping rules</small>"]
    generator --> output[".ecore, classes<br/><small>and the ANTLR parser</small>"]
  end
  subgraph run["When the application parses a file"]
    input["Input file<br/><small>such as a .config</small>"] --> runtime["antlr4emf-runtime<br/><small>parses and fills the model</small>"]
    runtime --> model["EMF model<br/><small>saved as XMI, for example</small>"]
  end
  output -- used by --> runtime
```

| Folder | Contents | Used |
| --- | --- | --- |
| `antlr4emf-generator/` | Turns a `.g4` grammar into an `.ecore` metamodel and its EMF classes | During the build |
| `antlr4emf-runtime/` | Turns a parsed file into an EMF model; saves and loads models as XMI | When the application runs |
| `antlr4emf-testing/` | Runs the test suites of a language: tokens, syntax, parse tree and model | In tests |
| `antlr4emf-gradle-plugin/` | The Gradle plugin `io.github.timeraider4u.antlr4emf`, which connects the other three; a build of its own | During the build |
| `example-dotconfig/` | The Linux kernel's `.config` files as EMF models, with metamodel and model builder written by hand; not published | |
| `testing/` | The test grammars from 2017; `testing/corner-cases/` describes the wanted metamodels | |

The generator's tests record which alternative ANTLR reports as matched
(`AltNumberTest`), for repeated groups and left recursion too.

## From grammar to metamodel

The generator follows these rules. The languages written by hand follow them
too, so they test the rules before the generator exists.

| In the grammar | In the metamodel |
| --- | --- |
| Parser rule | Class |
| Reference to a parser rule | Containment reference |
| Token | String attribute |
| No suffix, `?`, `+`, `*` | 1..1, 0..1, 1..\*, 0..\* |
| The same element in several places | Numbered features, such as `public_1` and `public_2` |
| Group in brackets that repeats | Its own class, such as `myrule_internal_group_1` |
| Token with fixed text, such as `=`, `NEWLINE` or `EOF` | Left out, unless it tells alternatives apart, such as `y`, `n` and `m` in a tristate |
| Element in one of several alternatives | 0..1, as only one alternative matches |
| `x (SEP x)*` with a separator of fixed text | One list `x`, 1..\*, instead of `x_1` and a group class |

ANTLR does not always say which alternative matched: it gives no number per
group, and a wrong one for left recursion (see `AltNumberTest`). The proposed
way is to match the ordered children of each node against the alternatives and
groups of its rule.

## Test suites

A language's examples live in `src/test/antlr4emf/<language id>/` of its
module, one file per test: every file whose name matches one of the language's
file patterns, such as `*.config`. Folders below it are groups, to any depth,
and only sort the examples. Every example is parsed from the start rule, by
default the first parser rule of the grammar. Other files, files and folders
whose name starts with a dot, empty folders and a missing folder are left
alone. Each example runs in stages, so a failure shows which step is wrong;
next to `foo.config`:

| File | Stage | Needed |
| --- | --- | --- |
| `foo.config.tokens.json` | The lexer gives these tokens, compared as JSON | Optional |
| (none) | The file lexes and parses without errors | Always runs |
| `foo.config.tree` | The parser builds this tree, one node per line | Optional |
| `foo.config.xmi` | The model equals this one, compared as a model; it must survive saving and loading as XMI in any case | Required |

Each run writes what every example gives to `build/antlr4emf/actual/<language
id>/`, in the same layout: `foo.config.tokens.json`, `foo.config.tree` and
`foo.config.xmi`. An example with syntax errors writes none of them, one whose
model cannot be built writes no model. A failure names the actual file: if it is
right, copy it next to the example, either only the `.xmi` or the tokens and the
tree as well. Tests never write into `src/test/`. See `LanguageSuites` in
`antlr4emf-testing`, and `example-dotconfig/src/test/antlr4emf/dotconfig/` for
examples.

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
