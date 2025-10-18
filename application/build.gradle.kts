import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
    java
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
    alias(libs.plugins.versions)
    id("architecture-documentation")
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
    testImplementation(libs.spring.boot.testcontainers)
    testImplementation(libs.testcontainers.junit.jupiter)
    testImplementation(libs.testcontainers.mssqlserver)
    testImplementation(libs.testcontainers.keycloak)
    testImplementation(libs.archunit.junit5)
    testImplementation(libs.jmolecules.archunit)
    testImplementation(libs.spring.modulith.starter.test)
    testImplementation(libs.spring.modulith.docs)

    testRuntimeOnly(libs.junit.platform.launcher)
    testRuntimeOnly(libs.mssql.jdbc)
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

// Customize the generateArchitectureDocs task provided by the architecture-documentation plugin
tasks.named<GenerateArchitectureDocs>("generateArchitectureDocs") {
    testClassPattern.set("com.markgravestock.bookmark.ModulithDocumentationTest.generateModulithDocumentation")
}

// Task to run TestApplication with Testcontainers for local development
tasks.register<JavaExec>("runTestApplication") {
    group = "application"
    description = "Run the application with Testcontainers for local development"
    mainClass.set("com.markgravestock.bookmark.TestApplication")
    classpath = sourceSets["main"].runtimeClasspath + sourceSets["integrationTest"].runtimeClasspath
}
