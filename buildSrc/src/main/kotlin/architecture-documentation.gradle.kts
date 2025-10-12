/**
 * Convention plugin for generating architecture documentation with Spring Modulith.
 *
 * This plugin:
 * - Applies the Java plugin (required for sourceSets)
 * - Registers a 'generateArchitectureDocs' task of type GenerateArchitectureDocs
 * - Configures sensible defaults that can be overridden
 *
 * To use in a project's build.gradle.kts:
 * ```
 * plugins {
 *     id("architecture-documentation")
 * }
 *
 * // Optional: customize the configuration
 * tasks.named<GenerateArchitectureDocs>("generateArchitectureDocs") {
 *     testClassPattern.set("com.example.MyDocTest.generateDocs")
 *     outputDirectory.set(layout.buildDirectory.dir("custom-docs"))
 * }
 * ```
 */

plugins {
    java
}

tasks.register<GenerateArchitectureDocs>("generateArchitectureDocs") {
    // Use test source set by default
    useJUnitPlatform()
    testClassesDirs = sourceSets["test"].output.classesDirs
    classpath = sourceSets["test"].runtimeClasspath

    // Set default test pattern - projects should override this
    testClassPattern.convention("*.ModulithDocumentationTest.generateModulithDocumentation")

    // Set default output directory
    outputDirectory.convention(project.layout.buildDirectory.dir("spring-modulith-docs"))
}
