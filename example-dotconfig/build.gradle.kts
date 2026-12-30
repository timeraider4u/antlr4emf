// Phase 1 of the plan: the .config language of the Linux kernel, with its metamodel and the code
// that fills it written by hand. Phase 3 replaces both by generated ones; not published.
// The grammars are copied unchanged from antlr4ide-lsp (kefax-lsp/src/main/antlr/dotconfig/, MIT,
// same author), so the parser keeps kefax's package at.jku.weiner.kefax.dotconfig.
plugins {
    id("antlr4emf.antlr")
    id("antlr4emf.language-tests")
}

description = "The Linux kernel's .config files as EMF models, written by hand"

dependencies {
    api(project(":antlr4emf-runtime"))
    testImplementation(project(":antlr4emf-testing"))
}
