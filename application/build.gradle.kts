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
        languageVersion = JavaLanguageVersion.of(24)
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
    }
}

dependencies {
    implementation(platform(SpringBootPlugin.BOM_COORDINATES))

    implementation(libs.spring.boot.starter.web)
    implementation(libs.spring.boot.starter.actuator)
    implementation(libs.spring.boot.starter.data.jpa)
    implementation(libs.flyway.core)
    implementation(libs.flyway.sqlserver)
    implementation(libs.springdoc.openapi.starter.webmvc.ui)
    implementation(libs.opentelemetry.spring.boot.starter)

    implementation(libs.azure.monitor.opentelemetry.autoconfigure)
    implementation(libs.spring.cloud.starter.bootstrap)
    implementation(libs.jmolecules.ddd)
    implementation(libs.jmolecules.onion.architecture)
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
    testImplementation(libs.reflections)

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
                implementation(libs.rest.assured)
                implementation(libs.testcontainers.junit.jupiter)
                implementation(libs.testcontainers.mssqlserver)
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

// Create architecture documentation task - dynamically generated from jMolecules annotations
tasks.register<JavaExec>("generateArchitectureDocs") {
    group = "documentation"
    description = "Generate architecture documentation from jMolecules annotations"

    dependsOn("compileTestJava")
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("com.markgravestock.bookmark.DiagramGenerator")

    doFirst {
        val outputDir = file("build/architecture-docs")
        outputDir.mkdirs()
        args = listOf(outputDir.absolutePath)
        println("Generating architecture diagrams from jMolecules annotations...")
        println("Output directory: ${outputDir.absolutePath}")
    }

    doLast {
        val outputDir = file("build/architecture-docs")
        println("Architecture diagrams generated in $outputDir")

        // List generated files
        outputDir.listFiles()?.forEach { file ->
            if (file.extension == "puml") {
                println("- ${file.name}")
            }
        }

        println("")
        println("To generate PNG diagrams:")
        println("1. Install PlantUML: https://plantuml.com/download")
        println("2. Run: java -jar plantuml.jar $outputDir/*.puml")
    }
}
