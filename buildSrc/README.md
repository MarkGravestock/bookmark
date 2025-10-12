# buildSrc - Custom Gradle Plugins

This directory contains reusable Gradle plugins and tasks for this project.

## Architecture Documentation Plugin

The `architecture-documentation` plugin provides a custom task to generate architecture documentation using Spring Modulith.

### Structure

```
buildSrc/
├── build.gradle.kts                          # buildSrc build configuration
└── src/main/kotlin/
    ├── GenerateArchitectureDocs.kt          # Custom task class
    └── architecture-documentation.gradle.kts # Convention plugin
```

### Usage

#### 1. Apply the Plugin

In your project's `build.gradle.kts`:

```kotlin
plugins {
    id("architecture-documentation")
}
```

#### 2. Customize (Optional)

The plugin registers a `generateArchitectureDocs` task with sensible defaults. You can customize it:

```kotlin
tasks.named<GenerateArchitectureDocs>("generateArchitectureDocs") {
    // Specify which test method generates the documentation
    testClassPattern.set("com.example.MyDocTest.generateDocs")

    // Customize output directory (default: build/spring-modulith-docs)
    outputDirectory.set(layout.buildDirectory.dir("custom-docs"))
}
```

#### 3. Run the Task

```bash
./gradlew generateArchitectureDocs
```

### Features

- **Configurable Test Pattern**: Specify which test method generates documentation
- **Configurable Output Directory**: Control where documentation files are generated
- **Headless Mode**: Runs in headless mode by default (useful for CI/WSL environments)
- **File Reporting**: Automatically lists generated `.puml` and `.adoc` files
- **PlantUML Instructions**: Provides instructions for generating PNG diagrams

### Task Properties

| Property | Type | Default | Description |
|----------|------|---------|-------------|
| `testClassPattern` | `Property<String>` | `*.ModulithDocumentationTest.generateModulithDocumentation` | The test method pattern to execute |
| `outputDirectory` | `DirectoryProperty` | `build/spring-modulith-docs` | Where documentation files are generated |

### How It Works

1. The task extends Gradle's `Test` task
2. It filters tests to run only the specified documentation generation test
3. Spring Modulith's `Documenter` API generates PlantUML and AsciiDoc files
4. The task reports generated files and provides instructions for diagram generation

### Reusing in Other Projects

To use this plugin in other projects:

1. Copy the entire `buildSrc` directory to your project root
2. Apply the plugin in your `build.gradle.kts`
3. Customize the `testClassPattern` to match your documentation test
4. Ensure you have Spring Modulith dependencies configured

### Requirements

- Gradle 8.0+
- Java 17+
- Spring Modulith dependencies
- A test that uses Spring Modulith's `Documenter` API

### Example Documentation Test

```java
@SpringBootTest
class ModulithDocumentationTest {

    @Test
    void generateModulithDocumentation() {
        var modules = ApplicationModules.of(MyApplication.class).verify();

        new Documenter(modules)
            .writeModulesAsPlantUml()
            .writeIndividualModulesAsPlantUml()
            .writeDocumentation();
    }
}
```

## Benefits of buildSrc

- **Type Safety**: Full IDE support with auto-completion and refactoring
- **Reusability**: Share build logic across modules
- **Version Control**: Build logic is versioned with your code
- **No Publishing**: No need to publish to a repository
- **Automatic Compilation**: Gradle compiles buildSrc automatically before building your project
