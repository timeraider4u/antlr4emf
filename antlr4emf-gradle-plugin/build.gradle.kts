import java.util.Properties

// The Gradle plugin io.github.timeraider4u.antlr4emf. It only configures builds: ANTLR and the
// antlr4emf artifacts are resolved by the build that applies it.
plugins {
    `java-gradle-plugin`
    id("antlr4emf.code-checks")
}

val repositoryProperties = Properties().apply {
    file("../gradle.properties").reader().use { load(it) }
}

group = "io.github.timeraider4u"
version = repositoryProperties.getProperty("version")
description = "Builds EMF models from an ANTLR 4 grammar"

gradlePlugin {
    plugins {
        create("antlr4emf") {
            id = "io.github.timeraider4u.antlr4emf"
            implementationClass = "io.github.timeraider4u.antlr4emf.gradle.Antlr4EmfPlugin"
            displayName = "antlr4emf"
            description = project.description
        }
    }
}

java {
    // Compiled with Java 25 for Error Prone, but for Java 17: the plugin runs in Gradle's own JVM,
    // and any Java 17 or newer starts a build.
    toolchain {
        languageVersion = JavaLanguageVersion.of(libs.versions.java.get())
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = 17
    options.compilerArgs.addAll(listOf("-Xlint:all", "-Werror"))
}

checkstyle {
    configDirectory = layout.projectDirectory.dir("../config/checkstyle")
}

tasks.jar {
    from(file("../LICENSE")) { into("META-INF") }
}

dependencies {
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.launcher)
}

tasks.test {
    useJUnitPlatform()
}

// The version of ANTLR the plugin adds to a language module's build.
val versions = mapOf("antlrVersion" to libs.versions.antlr.get())
tasks.processResources {
    inputs.properties(versions)
    filesMatching("**/plugin.properties") {
        expand(versions)
    }
}
