import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.*
import org.gradle.api.tasks.testing.Test
import java.io.File

/**
 * Custom Gradle task to generate architecture documentation using Spring Modulith.
 *
 * This task runs a specific test that generates architecture diagrams and documentation.
 * It can be customized for different projects by configuring:
 * - The test class pattern to match
 * - The output directory for generated docs
 * - Additional JVM arguments
 *
 * Usage in build.gradle.kts:
 * ```
 * tasks.register<GenerateArchitectureDocs>("generateArchitectureDocs") {
 *     testClassPattern.set("com.example.ModulithDocumentationTest.generateModulithDocumentation")
 *     outputDirectory.set(layout.buildDirectory.dir("spring-modulith-docs"))
 * }
 * ```
 */
abstract class GenerateArchitectureDocs : Test() {

    /**
     * The test class pattern to match (e.g., "com.example.MyDocTest.myTestMethod").
     * This determines which test will be executed to generate the documentation.
     */
    @get:Input
    abstract val testClassPattern: Property<String>

    /**
     * The output directory where documentation will be generated.
     * Defaults to build/spring-modulith-docs.
     */
    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    init {
        group = "documentation"
        description = "Generate architecture documentation using Spring Modulith"

        // Default output directory
        outputDirectory.convention(project.layout.buildDirectory.dir("spring-modulith-docs"))

        // Run in headless mode to avoid X11/AWT issues
        jvmArgs("-Djava.awt.headless=true")
    }

    @TaskAction
    override fun executeTests() {
        // Configure test filtering before execution
        filter {
            includeTestsMatching(testClassPattern.get())
        }

        logger.lifecycle("Generating architecture documentation with Spring Modulith...")
        logger.lifecycle("Test pattern: ${testClassPattern.get()}")
        logger.lifecycle("Output directory: ${outputDirectory.get()}")

        // Execute the tests
        super.executeTests()

        // Report generated files
        reportGeneratedFiles()
    }

    private fun reportGeneratedFiles() {
        val outputDir = outputDirectory.get().asFile

        logger.lifecycle("\nArchitecture documentation generated in $outputDir")

        if (outputDir.exists()) {
            val files = outputDir.walkTopDown()
                .filter { it.isFile && (it.extension == "puml" || it.extension == "adoc") }
                .toList()

            if (files.isNotEmpty()) {
                files.forEach { file ->
                    logger.lifecycle("- ${file.relativeTo(outputDir)}")
                }

                logger.lifecycle("\nTo generate PNG diagrams:")
                logger.lifecycle("1. Install PlantUML: https://plantuml.com/download")
                logger.lifecycle("2. Run: java -jar plantuml.jar $outputDir/**/*.puml")
            } else {
                logger.warn("No documentation files (.puml or .adoc) were generated.")
            }
        } else {
            logger.warn("Output directory does not exist: $outputDir")
        }
    }
}
