# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Important

- ALL instructions within this document MUST BE FOLLOWED, these are not optional unless explicitly stated.
- ASK FOR CLARIFICATION if you are uncertain of anything within the document.
- DO NOT edit more code than you have to.
- DO NOT WASTE TOKENS, be succinct and concise.

## Project Overview

- **Language**: Java 21
- **Build Tool**: Gradle with Kotlin DSL
- **Framework**: Spring Boot 3.5.5
- **Database**: SQL Server (with Flyway migrations)
- **Architecture**: Hexagonal (Onion) with DDD tactical patterns
- **Module Management**: Spring Modulith 1.4.2
- **Documentation**: jMolecules + Spring Modulith for architecture diagrams

## Core Development Rules (in priority order)

### 1. TDD Workflow - MANDATORY
- **Red**: Create a failing test first (integration test preferred)
- **Green**: Write minimal code to make it pass. Can be a naive implementation.
- **Refactor**: Improve in small steps
- Integration tests over unit tests (unless high complexity makes integration difficult)

**Test Location:**
- Integration tests: `application/src/integrationTest/java/`
- Unit tests: `application/src/test/java/`

**Run tests:**
- All tests: `./gradlew check`
- Unit tests only: `./gradlew test`
- Integration tests only: `./gradlew integrationTest`

### 2. Code Quality
- Use `var` where possible
- Named constants, small methods with meaningful names, small classes
- Keep cyclomatic complexity low
- Make intent clear in code
- No commented out code
- Inline code comments only to explain "why", not "what". Prefer to refactor to improve naming of method, variables.

**Constants:**
- Never use magic numbers or string literals
- Use library constants when available:
  - HTTP status codes: `org.apache.http.HttpStatus` constants (`SC_OK`, `SC_CREATED`, etc.)
  - Content types: `io.restassured.http.ContentType` constants (`JSON`, `HTML`, etc.)
- For domain-specific values, define local constants with meaningful names
- Constants should be `private static final` in the class where used, or in a dedicated constants class if shared

### 3. Dependencies & Cleanup
- Always use Gradle version catalog (libs.versions.toml)
- Never add dependencies directly in build.gradle.kts
- Remove unused methods/imports before finishing
- Ensure all tests pass before finishing

### 4. Architecture
- **Hexagonal Architecture** (Onion): Domain → Application → Infrastructure
- **Package Structure**:
  - `domain/` - Core business logic, entities, value objects, domain exceptions
  - `application/` - Use cases, commands, queries, application services
  - `infrastructure/` - Adapters (web controllers, persistence, external services)
- **DDD Tactical Patterns**: Entities, Value Objects, Aggregates, Repositories
- **jMolecules**: Use annotations (`@Entity`, `@ValueObject`, etc.) for architecture documentation
- **RESTful endpoints**: Follow REST conventions and RFC 7807 for error responses

**Spring Modulith Features:**
- **Module Verification**: Automatically verifies module boundaries and dependencies
- **Application Events**: Use Spring's `ApplicationEventPublisher` for domain events
  - Modulith tracks event publications for reliability
  - Events can be externalized to message brokers
  - `@Externalized` annotation for event routing
- **Documentation**: Automatic generation of component diagrams and module canvases
- **Observability**: Built-in metrics and tracing for module interactions

**Architecture Verification:**
- Run architecture tests: `./gradlew test` (includes ArchitectureTest and module verification)
- Generate diagrams: `./gradlew generateArchitectureDocs`
  - Output: `build/spring-modulith-docs/`
  - Includes: Component diagrams (C4), module canvases, aggregate docs