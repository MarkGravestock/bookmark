# JUNIE.md

This file provides guidance and operating rules for Junie (JetBrains autonomous programmer) when working with this repository.

Last updated: 2025-09-20 16:35 local

## Purpose
- Serve as the assistant configuration for this repo.
- Encode minimal-change practices, environment specifics, and project conventions Junie must follow.

## Project Overview (concise)
- Stack: Java 24, Spring Boot 3.5.x, Gradle
- Modules: 
  - application: main Spring Boot web app (REST)
  - performanceTest: Gatling performance tests
- Observability: OpenTelemetry with Azure Monitor auto-config when profile "azure" is active
- Datastore (dev/test): Microsoft SQL Server via Testcontainers and optional Docker Compose

## Operating Principles (rules Junie must follow)
1. Make the minimal set of changes necessary to satisfy the issue.
2. Follow TDD: write tests first, then code. Provide a failing test before writing code. Then write code to make the test pass.
3. Use Domain Driven Design (DDD) and SOLID principles.
2. Keep the user informed: maintain and update a clear plan using the update_status tool; finalize with submit.
3. Prefer specialized tools: search_project, get_file_structure, open, search_replace, run_test, build. Use Windows PowerShell semantics and backslashes in paths.
4. Never run interactive terminal commands; avoid multi-line shell commands. Use provided tools for file edits.
5. Respect existing profiles and configs:
   - Local development defaults from bootstrap.yaml
   - Azure profile enables Azure Monitor OpenTelemetry via BookmarkApplication bean
   - Integration tests must run with OTEL disabled (see application/src/integrationTest/resources/application.properties)
6. Tests and builds:
   - Unit tests: gradlew test
   - Integration tests: gradlew integrationTest (also runs with check)
   - Ensure integration tests can provision SQL Server via Testcontainers without external dependencies
7. Docker and services:
   - docker compose file: application/compose.yaml provides optional sqlserver and lgtm for local dev
   - Spring Boot service-connection label "mssql" is present for sqlserver
8. Code style and structure:
   - Keep new files near related code; prefer existing patterns and conventions
   - For Spring config, favor property-based settings unless code-level beans are required
9. Safety and observability:
   - Do not enable telemetry during tests; keep otel.sdk.disabled=true in integrationTest resources
   - When toggling Azure monitoring, use the "azure" profile only


## Workflow Checklist
- Analyze the issue and repository context.
- Draft a concise plan; publish via update_status.
- Identify the minimal code surface to change; search before editing.
- Implement changes using create/search_replace tools.
- If applicable, run targeted tests (run_test) or build (build) to verify.
- Update plan progress; if done, call submit with summary.

## Quick Commands (reference)
- Build all: ./gradlew build
- Unit tests only: ./gradlew test
- Integration tests: ./gradlew integrationTest
- Run app (local): ./gradlew bootRun
- Run app with Azure profile: ./gradlew bootRun --args='--spring.profiles.active=azure'

## Notes Specific to This Repo
- Java toolchain for application set to 24; performance tests may use a different toolchain
- Hibernate dialect and MS SQL JDBC driver are configured in application properties
- Testcontainers MSSQL image: mcr.microsoft.com/mssql/server:2022-latest

## Communication
- Use update_status to record plan and progress throughout the session.
- Provide a clear, brief summary with submit. Avoid unnecessary verbosity in code changes, but be explicit in rationale when needed.
