// The Gradle plugin io.github.timeraider4u.antlr4emf: a build of its own, because language modules
// apply it while their build is being configured. Its code checks come from build-logic.
pluginManagement {
    includeBuild("../build-logic")
}

plugins {
    // Downloads the Java 25 toolchain when none is installed.
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "antlr4emf-gradle-plugin"
