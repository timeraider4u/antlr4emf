pluginManagement {
    includeBuild("build-logic")
    // The Gradle plugin io.github.timeraider4u.antlr4emf: a build of its own, because language
    // modules apply it while their build is being configured.
    includeBuild("antlr4emf-gradle-plugin")
}

plugins {
    // Downloads the Java 25 toolchain when none is installed.
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        mavenCentral()
    }
}

rootProject.name = "antlr4emf"

// One include per module: Renovate reads a call with three strings as a dependency
// group:name:version and fails to look it up.
include("antlr4emf-generator")
include("antlr4emf-runtime")
include("antlr4emf-testing")
// Languages written by hand (phases 1 and 2 of the plan); not published.
include("example-dotconfig")
