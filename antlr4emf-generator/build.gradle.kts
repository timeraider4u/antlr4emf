plugins {
    // For the test grammars that pin down ANTLR's alternative numbers; the generator has no
    // grammar of its own.
    id("antlr4emf.antlr")
}

description = "Turns an ANTLR 4 grammar into an EMF metamodel and its EMF classes"

dependencies {
    implementation(libs.emf.ecore)
}

// Each rule context records the number of the alternative it matched, without editing the
// grammars (see AltNumberTest).
tasks.generateTestGrammarSource {
    packageName = "io.github.timeraider4u.antlr4emf.generator.altnum"
    arguments.add("-DcontextSuperClass=org.antlr.v4.runtime.RuleContextWithAltNum")
}
