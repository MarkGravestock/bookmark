# CLAUDE.md

## Core Development Rules (in priority order)

### 1. TDD Workflow - MANDATORY
- **Red**: Create a failing test first (integration test preferred)
- **Green**: Write minimal code to make it pass. Can be a naive implmentation. 
- **Refactor**: Improve in small steps
- Integration tests over unit tests (unless high complexity makes integration difficult)

### 2. Code Quality
- Use `var` where possible
- Named constants, small methods with meaningful names, small classes
- Keep cyclomatic complexity low
- Make intent clear in code
- No commented out code
- Comments only to explain "why", not "what"

### 3. Dependencies & Cleanup
- Always use Gradle version catalog (libs.versions.toml)
- Never add dependencies directly in build.gradle.kts
- Remove unused methods/imports before finishing
- Ensure all tests pass before finishing

### 4. Architecture
- Hexagonal architecture (Domain → Application → Infrastructure)
- DDD tactical patterns
- RESTful endpoints

## Key Commands
- `./gradlew integrationTest` - Run integration tests
- `./gradlew build` - Full build
- `./gradlew bootRun` - Run application

## Project Structure
- `application/` - Spring Boot app (Java 24)
- Integration tests in `src/integrationTest/`

## Deployment
- Pulumi + Azure: `cd application/deployment && pulumi up`