plugins {
    // For the test grammar Pairs.g4; the module has no grammar of its own.
    id("antlr4emf.antlr")
    id("antlr4emf.language-tests")
}

description = "Runs the test suites of a language: tokens, syntax, parse tree and model"

dependencies {
    api(project(":antlr4emf-runtime"))
    // Suites are JUnit 5 test factories.
    api(platform(libs.junit.bom))
    api(libs.junit.jupiter)
    implementation(libs.gson)
}

tasks.generateTestGrammarSource {
    packageName = "io.github.timeraider4u.antlr4emf.testing.pairs"
}
