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

include("antlr4emf-generator", "antlr4emf-runtime", "antlr4emf-testing")
