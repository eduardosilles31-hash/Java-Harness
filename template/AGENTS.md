# AGENTS.md — Developer & AI Agent Guide

This repository uses **Java 21** with **Maven Wrapper (`./mvnw`)** and **`just`** for task automation.

## Available Commands
Always use `just` (or `./mvnw`) — **never** use a global `mvn` installation (run `just --list` to inspect all recipes):
- `just fmt` — format Java code with Spotless.
- `just lint` — run static checks and formatting verification.
- `just test` — run JUnit 5 and ArchUnit tests.
- `just check` — run all quality gates (`./mvnw verify`).
- `just build` — build the executable JAR without running tests.
- `just run` — build the executable JAR and run `Main`.
- `just clean` — clean compiled files (`target/`).
- `just doctor` - verify if the enviroment (Java, Maven, Git, Gitleaks) is healthy
- `just secrets` - scan files and git history for leaked secrets (Gitleaks).

## Project Architecture
The codebase enforces a strict layered architecture (verified by `ArchitectureTest.java`):
- `domain/` — pure domain entities and rules (MUST NOT depend on `service` or `repository`).
- `repository/` — data storage and persistence.
- `service/` — business logic and validation.
- `Main.java` (root package) — application entry point; MUST communicate only with `service/`, NEVER directly with `repository/`.

## Strict Rules
1. **Never** delete, comment out, or weaken rules in `ArchitectureTest.java` to bypass failures.
2. **Never** weaken, remove, or narrow unit tests to hide a bug in production code; fix the production implementation instead.
3. Write JUnit 5 tests for any new logic added in `service/` or `domain/`.
4. Do not use wildcard imports (`import ...*`) and remove unused imports.
5. Never commit secrets, API keys, tokens, or `.env` files.
6. Follow **Conventional Commits** for all commit messages (e.g., `feat:`, `fix:`, `test:`, `refactor:`, `docs:`, `chore:`).

## Definition of Done
Before finishing any task, always run:
1. `just fmt`
2. `just check`
3. `just secrets` (when inside the sandbox/CI)

Only consider a task complete when `just check` passes with zero errors.