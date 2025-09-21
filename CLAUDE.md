# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

### Key Guidance
- Develop using outside in TDD principles.
  - Creating a failing test. Then write the code to make it pass. Then refactor in small steps.
- Ensure that integration tests are preferred over unit tests. Unit test should be used when integration tests become difficult to write
    or when the code under test has high complexity.
- Prefer a hexagonal architecture which separates domain logic from infrastructure.
- Use DDD tactical patterns to structure code. Refer to projects mentioned in [this page](https://github.com/MarkGravestock/DDD-Resources/blob/master/DDD_Examples.md)
- Use restful principle to structure endpoints.
- Prefer using named constants, small methods with meaningful names, and small classes. keep cyclomatic complexity low. Make intent clear in code.
- Do basic checks before finishing a task. e.g. make sure unused methods are removed, unused imports are removed, ensure all tests pass etc.
- **IMPORTANT**: Always use the Gradle version catalog (libs.versions.toml) for dependency management. Never add dependencies directly as strings in build.gradle.kts - always add them to the version catalog first, then reference them using `libs.` notation.
### Key Java Rules
- Use var where possible
- don't leave commented out code
- use comments to explain why you're doing something only, otherwise focus on meaningful code name and refactor to express intenti 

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

## Deployment

The project includes Infrastructure as Code using **Pulumi** with TypeScript for Azure deployment:

### Deployment Commands
- `cd application/deployment && npm install` - Install deployment dependencies
- `cd application/deployment && pulumi up` - Deploy infrastructure and application
- `cd application/deployment && pulumi destroy` - Tear down infrastructure

### Azure Infrastructure
The Pulumi deployment creates:
- **Azure Container Registry**: For storing Docker images
- **Azure Container Apps**: Serverless container hosting with auto-scaling (1-2 replicas)
- **Log Analytics Workspace**: For centralized logging (30-day retention)
- **Application Insights**: For application monitoring and telemetry
- **Azure Container Apps Environment**: Managed environment with integrated logging

### Deployment Process
1. Builds Docker image locally with tag `bookmark:0.0.1-SNAPSHOT`
2. Pushes image to Azure Container Registry as `bookmark:latest`
3. Deploys container app with:
   - External ingress on port 8080
   - Azure profile enabled
   - Application Insights connection configured
   - Azure SQL Database Serverless connection
   - 0.5 CPU and 1Gi memory allocation

The application automatically gets Azure monitoring when deployed, using the connection string from Application Insights.

### Required Configuration for Deployment

**Pulumi Configuration (required for deployment):**
- `sqlAdminLogin`: SQL Server admin username (non-secret)
- `sqlAdminPassword`: SQL Server admin password (secret)

**GitHub Actions Secrets (if using CI/CD):**
Add these secrets to your GitHub repository:
- `SQL_ADMIN_LOGIN`: Username for Azure SQL Server admin
- `SQL_ADMIN_PASSWORD`: Password for Azure SQL Server admin

**Local Development:**
For local development, the application uses TestContainers with SQL Server. No additional configuration needed.

**Azure SQL Database Details:**
- **Tier**: General Purpose Serverless (GP_S_Gen5)
- **Capacity**: 1 vCore minimum, 0.5 vCore minimum capacity
- **Auto-pause**: 60 minutes (minimum setting)
- **Storage**: 1 GB
- **Connectivity**: Public network access enabled with firewall rule for Azure services

## Module Structure

- `application/`: Core Spring Boot application
  - `src/main/java/`: Main application code
  - `src/test/java/`: Unit tests
  - `src/integrationTest/java/`: Integration tests
  - `deployment/`: Pulumi infrastructure code for Azure deployment
- `performanceTest/`: Gatling performance tests