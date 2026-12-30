plugins {
    id("antlr4emf.java-module")
}

description = "Runs the test suites of a language: tokens, syntax, parse tree and model"

dependencies {
    api(project(":antlr4emf-runtime"))
}
