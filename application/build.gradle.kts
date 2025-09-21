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

// Create architecture documentation task
tasks.register("generateArchitectureDocs") {
    group = "documentation"
    description = "Generate architecture documentation from jMolecules annotations"

    doLast {
        val outputDir = file("build/architecture-docs")
        outputDir.mkdirs()

        // Create PlantUML diagrams manually based on our jMolecules structure
        val domainDiagram = """
@startuml domain-model
!include <C4/C4_Container>

title Bookmark Application - Domain Model

package "Domain Layer" {
    class Bookmark <<Entity>> {
        -id: Long
        -userId: UserId
        -title: BookmarkTitle
        -url: BookmarkUrl
        -description: String
        -createdAt: Instant
    }

    class UserId <<ValueObject>> {
        -value: String
    }

    class BookmarkTitle <<ValueObject>> {
        -value: String
    }

    class BookmarkUrl <<ValueObject>> {
        -value: String
    }

    interface BookmarkRepository <<Repository>> {
        +save(bookmark: Bookmark): Bookmark
        +findByUserId(userId: UserId): List<Bookmark>
    }

    Bookmark *-- UserId
    Bookmark *-- BookmarkTitle
    Bookmark *-- BookmarkUrl
}

@enduml
        """.trimIndent()

        val onionDiagram = """
@startuml onion-architecture
!include <C4/C4_Container>

title Bookmark Application - Onion Architecture

package "Infrastructure Layer" {
    class BookmarkController <<Web Controller>>
    class BookmarkResponse <<Web Response>>
    class JpaBookmarkRepository <<Repository Implementation>>
}

package "Application Layer" {
    class BookmarkApplicationService <<Application Service>>
    class CreateBookmarkCommand <<Command>>
    class GetBookmarksQuery <<Query>>
}

package "Domain Layer" {
    class Bookmark <<Entity>>
    class UserId <<Value Object>>
    class BookmarkTitle <<Value Object>>
    class BookmarkUrl <<Value Object>>
    interface BookmarkRepository <<Repository>>
}

BookmarkController --> BookmarkApplicationService
BookmarkController --> CreateBookmarkCommand
BookmarkController --> GetBookmarksQuery
BookmarkApplicationService --> BookmarkRepository
BookmarkApplicationService --> Bookmark
JpaBookmarkRepository ..|> BookmarkRepository

@enduml
        """.trimIndent()

        val c4ContextDiagram = """
@startuml c4-context
!include <C4/C4_Context>

title Bookmark Application - C4 Context Diagram

Person(user, "User", "A person who wants to manage bookmarks")

System(bookmarkApp, "Bookmark Application", "Allows users to create and manage bookmarks")

System_Ext(browser, "Web Browser", "User's web browser")
System_Ext(database, "SQL Server Database", "Stores bookmark data")

Rel(user, browser, "Uses")
Rel(browser, bookmarkApp, "Makes API calls to", "HTTPS/REST")
Rel(bookmarkApp, database, "Reads from and writes to", "JDBC")

@enduml
        """.trimIndent()

        val c4ContainerDiagram = """
@startuml c4-container
!include <C4/C4_Container>

title Bookmark Application - C4 Container Diagram

Person(user, "User", "A person who wants to manage bookmarks")

System_Boundary(bookmarkSystem, "Bookmark Application") {
    Container(webApp, "Spring Boot Web Application", "Java 24, Spring Boot", "Provides REST API for bookmark management")
    Container(database, "Database", "SQL Server", "Stores bookmark data")
}

Rel(user, webApp, "Makes API calls to", "HTTPS/REST")
Rel(webApp, database, "Reads from and writes to", "JDBC")

@enduml
        """.trimIndent()

        file("$outputDir/domain-model.puml").writeText(domainDiagram)
        file("$outputDir/onion-architecture.puml").writeText(onionDiagram)
        file("$outputDir/c4-context.puml").writeText(c4ContextDiagram)
        file("$outputDir/c4-container.puml").writeText(c4ContainerDiagram)

        println("Architecture diagrams generated in $outputDir")
        println("- domain-model.puml")
        println("- onion-architecture.puml")
        println("- c4-context.puml")
        println("- c4-container.puml")
        println("")
        println("To generate PNG diagrams:")
        println("1. Install PlantUML: https://plantuml.com/download")
        println("2. Run: java -jar plantuml.jar $outputDir/*.puml")
    }
}
