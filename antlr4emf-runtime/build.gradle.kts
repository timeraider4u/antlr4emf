plugins {
    id("antlr4emf.java-module")
}

description = "Turns a parsed file into an EMF model; the only module an application needs"

dependencies {
    api(libs.antlr.runtime)
    api(libs.emf.ecore)
    api(libs.emf.ecore.xmi)
}
