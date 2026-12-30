// Shared setup for every Java module: group, Java 25, JUnit 5 (decisions 7 and 8).
plugins {
    `java-library`
    id("antlr4emf.code-checks")
}

val libs = the<org.gradle.accessors.dm.LibrariesForLibs>()

group = "io.github.timeraider4u"
version = rootProject.version

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(libs.versions.java.get())
    }
    withSourcesJar()
}

// Every jar carries the licence.
val licenceFile = rootProject.layout.projectDirectory.file("LICENSE")
tasks.withType<Jar>().configureEach {
    from(licenceFile) { into("META-INF") }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = libs.versions.java.get().toInt()
    options.compilerArgs.addAll(listOf("-Xlint:all", "-Werror"))
}

dependencies {
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.launcher)
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
