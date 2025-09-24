# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Important

- ALL instructions within this document MUST BE FOLLOWED, these are not optional unless explicitly stated.
- ASK FOR CLARIFICATION If you are uncertain of anything within the document.
- DO NOT edit more code than you have to.
- DO NOT WASTE TOKENS, be succinct and concise.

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
- Use a Hexagonal architecture (Domain → Application → Infrastructure)
- Use DDD tactical patterns
- RESTful endpoints