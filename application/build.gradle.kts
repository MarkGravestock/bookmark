import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
    java
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
    alias(libs.plugins.versions)
}

group = "com.markgravestock"
version = "0.0.1-SNAPSHOT"
description = "bookmark"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

dependencyManagement {
    imports {
        mavenBom(libs.opentelemetry.bom.get().toString())
        mavenBom(libs.spring.cloud.bom.get().toString())
        mavenBom(libs.testcontainers.bom.get().toString())
        mavenBom(libs.spring.modulith.bom.get().toString())
    }
}

dependencies {
    implementation(platform(SpringBootPlugin.BOM_COORDINATES))

    implementation(libs.spring.boot.starter.web)
    implementation(libs.spring.boot.starter.actuator)
    implementation(libs.spring.boot.starter.data.jpa)
    implementation(libs.spring.boot.starter.security)
    implementation(libs.spring.boot.starter.oauth2.resource.server)
    implementation(libs.flyway.core)
    implementation(libs.flyway.sqlserver)
    implementation(libs.springdoc.openapi.starter.webmvc.ui)
    implementation(libs.opentelemetry.spring.boot.starter)

    implementation(libs.azure.monitor.opentelemetry.autoconfigure)
    implementation(libs.spring.cloud.starter.bootstrap)
    implementation(libs.jmolecules.ddd)
    implementation(libs.jmolecules.onion.architecture)
    implementation(libs.spring.modulith.starter.core)
    implementation(libs.spring.modulith.events.api)
    implementation(libs.spring.modulith.observability)
    runtimeOnly(libs.mssql.jdbc)

    compileOnly(libs.lombok)
    annotationProcessor(libs.lombok)

    developmentOnly(libs.spring.boot.devtools)
    developmentOnly(libs.spring.boot.docker.compose)

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.testcontainers.junit.jupiter)
    testImplementation(libs.testcontainers.mssqlserver)
    testImplementation(libs.archunit.junit5)
    testImplementation(libs.jmolecules.archunit)
    testImplementation(libs.spring.modulith.starter.test)
    testImplementation(libs.spring.modulith.docs)

    testRuntimeOnly(libs.junit.platform.launcher)
}

// Define a dedicated integrationTest suite with its own source set (src/integrationTest/...)
testing {
    suites {
        val test by getting(JvmTestSuite::class)
        val integrationTest by registering(JvmTestSuite::class) {
            useJUnitJupiter()
            dependencies {
                implementation(project())
                implementation(libs.spring.boot.starter.test)
                implementation(libs.spring.security.test)
                implementation(libs.rest.assured)
                implementation(libs.testcontainers.junit.jupiter)
                implementation(libs.testcontainers.mssqlserver)
                implementation(libs.testcontainers.keycloak)
                implementation(libs.spring.boot.testcontainers)
                compileOnly(libs.lombok)
                annotationProcessor(libs.lombok)
                runtimeOnly(libs.junit.platform.launcher)
                runtimeOnly(libs.mssql.jdbc)
            }
        }
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}

// Run integration tests as part of 'check'
tasks.named("check") {
    dependsOn(testing.suites.named("integrationTest"))
}

// Generate architecture documentation using Spring Modulith
tasks.register<Test>("generateArchitectureDocs") {
    group = "documentation"
    description = "Generate architecture documentation using Spring Modulith"

    useJUnitPlatform()
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath

    // Run in headless mode to avoid X11/AWT issues in WSL
    jvmArgs = listOf("-Djava.awt.headless=true")

    filter {
        includeTestsMatching("com.markgravestock.bookmark.ModulithDocumentationTest.generateModulithDocumentation")
    }

    doFirst {
        println("Generating architecture documentation with Spring Modulith...")
        println("Output directory: build/spring-modulith-docs")
    }

    doLast {
        val outputDir = file("build/spring-modulith-docs")
        println("\nArchitecture documentation generated in $outputDir")

        // List generated files
        if (outputDir.exists()) {
            outputDir.walkTopDown()
                .filter { it.isFile && (it.extension == "puml" || it.extension == "adoc") }
                .forEach { file ->
                    println("- ${file.relativeTo(outputDir)}")
                }

            println("\nTo generate PNG diagrams:")
            println("1. Install PlantUML: https://plantuml.com/download")
            println("2. Run: java -jar plantuml.jar $outputDir/**/*.puml")
        }
    }
}
