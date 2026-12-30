# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

`library-backend` is a Spring Boot 4.1 REST API (Java 25, Maven) for a library book reservation system, built as the final evaluation of the MitoCode Java AI Full Stack course. It follows the structure and conventions of `mediapp-backend`. Code comments and user-facing messages are in Spanish.

## Commands

Use the Maven wrapper (`./mvnw` in Git Bash, `.\mvnw.cmd` in PowerShell):

- Build: `./mvnw clean package`
- Run with PostgreSQL: `./mvnw spring-boot:run`
- Run without a database (H2 in memory + sample data): `./mvnw spring-boot:run -Dspring-boot.run.profiles=h2`
- All tests: `./mvnw test` (integration tests use the `h2` profile)

## Database

PostgreSQL configured in `src/main/resources/application.yaml` via `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` env vars (defaults match `docker-compose.yml`). `spring.jpa.hibernate.ddl-auto: update` — the schema is generated from the JPA entities. Never commit credentials.

## Architecture

Layered structure under `com.mitocode`: `controller` -> `service` -> `repo` -> `model`, plus `dto`, `config` (`MapperConfig`, `MessageConfig`, `PageableConfig`), `exception` (`ResponseExceptionHandler`) and `util` (`CORS`).

- Layers depend on interfaces with an `I` prefix (`IBookService`, `IBookRepo`) implemented by `*Impl` classes.
- Constructor injection with Lombok `@RequiredArgsConstructor` on `private final` fields.
- Services extend `CRUDImpl<T, ID>` (which updates through Java reflection: `setId<ClassName>`) and implement `ICRUD`.
- Controllers are versioned under `/v1/...` and convert with `ModelMapper` (`defaultMapper`, `bookMapper`, `reservationMapper`).

Entity conventions: Lombok `@Data @AllArgsConstructor @NoArgsConstructor` plus `@EqualsAndHashCode(onlyExplicitlyIncluded = true)` with `@EqualsAndHashCode.Include` on the ID only; IDs are `Integer id<Entity>` with `GenerationType.IDENTITY`; columns declare explicit `nullable`/`length`; foreign keys use `@JoinColumn(name = "id_<entity>", foreignKey = @ForeignKey(name = "fk_<table>_<ref>"))`.

## Agents, Skills
SKILLS are located in ./.agents/skills
AGENTS are located in ../.agents/subagents
FEATURES are located in ../.agents/features
