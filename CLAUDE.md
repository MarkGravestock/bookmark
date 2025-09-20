# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Spring Boot bookmark application built with Java 24 and Gradle. The project uses a multi-module structure with:
- `application`: Main Spring Boot web application with REST endpoints
- `performanceTest`: Gatling performance testing module

## Architecture

- **Framework**: Spring Boot 3.5.5 with Spring Web and Actuator
- **Observability**: OpenTelemetry instrumentation with Azure Monitor integration
- **Testing**: Separate test suites for unit tests and integration tests (using REST Assured)
- **Performance Testing**: Gatling-based load testing in dedicated module

The application includes Azure OpenTelemetry monitoring configuration that activates with the "azure" profile.

## Development Commands

### Build and Test
- `./gradlew build` - Full build including all tests
- `./gradlew test` - Run unit tests only
- `./gradlew integrationTest` - Run integration tests
- `./gradlew check` - Run all checks including integration tests

### Running the Application
- `./gradlew bootRun` - Run the Spring Boot application
- `./gradlew bootRun --args='--spring.profiles.active=azure'` - Run with Azure monitoring

### Performance Testing
- `./gradlew :performanceTest:gatlingRun` - Execute Gatling performance tests

### Development Tools
- Application includes Spring Boot DevTools for hot reloading
- Docker Compose support is available for development dependencies

## Key Configuration

- Java toolchain version: 24 (application), 21 (performance tests)
- Spring Cloud dependencies managed via BOM
- Integration tests use dedicated source set at `src/integrationTest/`
- Main application endpoint: `/hello` (returns greeting with timestamp)

## Module Structure

- `application/`: Core Spring Boot application
  - `src/main/java/`: Main application code
  - `src/test/java/`: Unit tests
  - `src/integrationTest/java/`: Integration tests
- `performanceTest/`: Gatling performance tests