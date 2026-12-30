# Notes for coding agents

The plan, the decisions and the mapping rules are in the project document
"antlr4emf: EMF models from ANTLR 4 grammars"
(https://claude.ai/artifact/SA3VZVmGbZbbAkP6onZG6o). Record new findings and changed decisions
there. The 2017 proposal is on the `legacy` branch and tag.

## Build

`./gradlew build` compiles with Error Prone, checks formatting (Spotless), size limits
(Checkstyle and `checkFileLength`) and runs the tests. `./gradlew spotlessApply` formats the Java
code. `antlr4emf-gradle-plugin/` is a build of its own: `./gradlew build` checks it too, but run its
tasks with `../gradlew` inside it.

## Coverage

Codecov judges coverage; `codecov.yml` sets its targets. Bring in no second coverage tool.

- Before pushing, run the tests with JaCoCo for each module you changed, for example
  `./gradlew :antlr4emf-runtime:test :antlr4emf-runtime:jacocoTestReport`, or
  `../gradlew test jacocoTestReport` in `antlr4emf-gradle-plugin`. Read the changed lines in
  `build/reports/jacoco/test/jacocoTestReport.xml` and add tests for those not covered, so the
  changed lines reach the patch target of 95%.
- Plugin code that only runs when a build runs, such as a task's `doFirst`, `doLast` and lazy
  providers, is not run by `ProjectBuilder`: test it by running the task's actions or reading its
  inputs. Tests on `GradleRunner` run in another process and count for nothing.
- Code moved to another file counts as changed lines too.

## File length

At most 400 lines per code file, every line counted (see README, Conventions). Run
`./gradlew checkFileLength` before committing.

## Commits and pull requests

- `main` is protected: every change goes through a pull request, which is squash-merged once the
  "Gradle build" check passes.
- A pull request title says what changes in plain words, such as "Set up the Gradle build, code
  checks and CI".
- Work items of the plan (phases, milestones, steps, work packages) are named only in the project
  document, as they change at any time. Code, comments, build files, README, this file, branch
  names, commit message subjects and pull request titles never name them.
- The exceptions are bodies. The first line of a pull request description names the work item the
  pull request belongs to in full, as the project document has it, such as "Phase 1 of the plan:
  .config by hand". The body of a commit message may name it the same way, never in its first
  line.
- Work items are never split into sub-tasks. If one is too big, or part of it does not belong
  there, propose smaller items at the top level of the plan in the project document, and split
  only once the owner confirms.
- Commit messages are plain sentences, without prefixes such as `feat:`, and say why as well as
  what.
