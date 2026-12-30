// For modules with examples for antlr4emf-testing in src/test/antlr4emf/. Gradle passes no system
// properties to tests and does not know the examples are inputs:
//   ./gradlew test -Dantlr4emf.updateExpected=true   writes the expectation files.
plugins {
    java
}

tasks.named<Test>("test") {
    inputs.files(fileTree("src/test/antlr4emf")).withPathSensitivity(PathSensitivity.RELATIVE)
    val update = providers.systemProperty("antlr4emf.updateExpected")
    if (update.isPresent) {
        systemProperty("antlr4emf.updateExpected", update.get())
        outputs.upToDateWhen { false }
    }
}
