// Code checks for every Java module (decision 12): Error Prone, Spotless, Checkstyle, JaCoCo.
// Generated code (ANTLR parsers, later EMF classes) is never checked. Run ./gradlew spotlessApply
// to format.
import net.ltgt.gradle.errorprone.errorprone

plugins {
    java
    checkstyle
    jacoco
    id("net.ltgt.errorprone")
    id("com.diffplug.spotless")
}

val libs = the<org.gradle.accessors.dm.LibrariesForLibs>()

dependencies {
    errorprone(libs.errorprone.core)
}

tasks.withType<JavaCompile>().configureEach {
    options.errorprone {
        disableWarningsInGeneratedCode = true
        excludedPaths = ".*/build/generated[^/]*/.*"
        allErrorsAsWarnings = false
    }
}

spotless {
    java {
        target("src/*/java/**/*.java")
        // Google style; also orders imports and removes unused ones.
        googleJavaFormat(libs.versions.google.java.format.get())
        forbidWildcardImports()
    }
}

checkstyle {
    toolVersion = libs.versions.checkstyle.get()
    configDirectory = rootProject.layout.projectDirectory.dir("config/checkstyle")
    maxWarnings = 0
}

tasks.withType<Checkstyle>().configureEach {
    // Only hand-written code: generators add their sources to the source sets.
    exclude { it.file.path.contains("/build/generated") }
}

jacoco {
    toolVersion = libs.versions.jacoco.get()
}

tasks.named<Test>("test") {
    finalizedBy(tasks.named("jacocoTestReport"))
}

tasks.named<JacocoReport>("jacocoTestReport") {
    reports {
        xml.required = true
        html.required = true
    }
    // Leave generated parsers out of the coverage numbers: their class names come from the .g4 files.
    val generated = fileTree(layout.buildDirectory.dir("generated-src/antlr")) { include("**/*.java") }
    classDirectories.setFrom(files(classDirectories.files.map { dir ->
        fileTree(dir) {
            exclude(generated.files.map { "**/${it.nameWithoutExtension}.class" })
            exclude(generated.files.map { "**/${it.nameWithoutExtension}$*.class" })
        }
    }))
}
