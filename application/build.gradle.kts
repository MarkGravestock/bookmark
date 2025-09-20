import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
    java
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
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
    }
}

dependencies {
    implementation(platform(SpringBootPlugin.BOM_COORDINATES))

    implementation(libs.spring.boot.starter.web)
    implementation(libs.spring.boot.starter.actuator)
    implementation(libs.opentelemetry.spring.boot.starter)
    implementation(libs.azure.monitor.opentelemetry.autoconfigure)
    implementation(libs.spring.cloud.starter.bootstrap)

    developmentOnly(libs.spring.boot.devtools)
    developmentOnly(libs.spring.boot.docker.compose)

    testImplementation(libs.spring.boot.starter.test)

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
                runtimeOnly(libs.junit.platform.launcher)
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
