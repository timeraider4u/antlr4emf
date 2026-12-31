// For modules with examples for antlr4emf-testing in src/test/antlr4emf/. Gradle does not know
// that the examples are inputs of the tests, nor that the actual files they write are outputs.
plugins {
    java
}

tasks.named<Test>("test") {
    inputs.files(fileTree("src/test/antlr4emf")).withPathSensitivity(PathSensitivity.RELATIVE)
    outputs.dir(layout.buildDirectory.dir("antlr4emf/actual"))
}
