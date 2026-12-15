# DnD-Server

REST API for **Dungeons & Dragons 5e (2014) character sheets**. It is the backend of a personal character-sheet app (the Android client is [DnD-App](https://github.com/FedericoValsagna/DnD-App)) and it is **early-stage, work in progress**.

It is also an experiment: I wanted to see how far I could get building a real backend with an AI coding agent ([Claude Code](https://claude.com/claude-code)). See [How this project is built](#how-this-project-is-built).

## What it does

All endpoints are versioned under `/api/v1`.

- **Characters** – create, list, get, delete; update name, ability scores, max hit points, skill proficiencies, classes (multiclassing is supported by the model) and subclass.
- **Derived stats** computed by the server, not stored: ability modifiers, proficiency bonus, skill bonuses, saving throws, class proficiencies (armor, weapons, tools), armor class (with an optional manual override), initiative and speed (from a base speed set per character).
- **Class catalog** – `GET /api/v1/classes` exposes the Player's Handbook classes and subclasses. Each character returns the class and subclass features gained up to its level.
- **Combat** – take damage, heal, temporary hit points, death saves, revive. Life status (alive / dying / stable / dead) is derived from HP and death saves.
- **Class resources** – features that grant limited uses (e.g. Channel Divinity) get a computed maximum and recharge type; `PUT /resources/{resource}` tracks spent uses.
- **Spellcasting** – spell slots (including the multiclass table), Warlock Pact Magic and Mystic Arcanum, spell save DC and spell attack bonus.
- **Conditions** – inspiration and exhaustion levels, with their effect on speed and maximum hit points.
- **Rests** – short rest (spend Hit Dice) and long rest, each one recovering the matching resources and slots.

Not modeled yet: races, backgrounds, feats, equipment, spell lists (only slots are tracked), authentication (see [Security note](#security-note)).

## Stack

| Area | Tools |
|---|---|
| Language / framework | Kotlin 2.3, Spring Boot 4.1 (Web MVC, Data JPA, Validation, Actuator), Java 21 |
| Database | PostgreSQL 16, Flyway migrations (`src/main/resources/db/migration`), Hibernate in `validate` mode |
| API docs | OpenAPI / Swagger UI (springdoc), enabled in the `dev` profile |
| Testing | JUnit 5, Testcontainers (real PostgreSQL), Kover coverage with an **80% minimum** that fails the build |
| Static analysis | detekt, ktlint |
| Architecture rules | Konsist |
| CI | GitHub Actions |
| Runtime | Docker, Docker Compose |
| Manual testing | Postman collection (`postman/`) |

## Architecture

Hexagonal (ports & adapters):

```
com.valsagnapps.dndapp
├── domain/                    # Pure Kotlin: D&D rules, models, value objects. No Spring, no JPA.
├── application/
│   ├── port/inbound/          # Use case interfaces (CreateCharacterUseCase, ...)
│   ├── port/outbound/         # What the app needs from outside (CharacterRepository)
│   └── service/               # Use case implementations
├── adapter/
│   ├── inbound/web/           # REST controllers and DTOs
│   └── outbound/persistence/  # JPA entities, Spring Data repositories, mappers
└── config/                    # Bean wiring
```

The rules are enforced by tests, not just by convention (`src/test/.../architecture/ArchitectureTest.kt`):

- dependencies point inwards (`adapter -> application -> domain`);
- `domain` and `application` do not import Spring, JPA or Jakarta Validation;
- web DTOs stay in the web adapter, JPA entities stay in the persistence adapter.

## Quality gates

Every pull request runs the CI workflow (`.github/workflows/ci.yml`):

1. **Lint** – `ktlintCheck` + `detekt`
2. **Tests** – unit tests for domain and services, `@WebMvcTest` for controllers, `@DataJpaTest` against a real PostgreSQL via Testcontainers (so Flyway migrations are exercised)
3. **Coverage** – Kover, build fails under 80% line coverage
4. **Build** – full `./gradlew build`

Two extra checks run as tests:

- **Architecture tests** (Konsist), described above.
- **`PostmanCollectionTest`** – fails if the Postman collection and the API endpoints don't match, so the collection can't fall out of date.

`main` is protected: changes go in through PRs with green CI.

## Running locally

Requirements: Docker. To run the build and tests you also need **JDK 21** (Testcontainers uses Docker to start PostgreSQL).

The database password is read from a Docker secret. Create it first (the `secrets/` folder is gitignored):

```bash
mkdir -p secrets
echo "choose-a-password" > secrets/dev_db_password.txt
```

Start PostgreSQL + the API in Docker (dev profile):

```bash
make dev
```

Or, without `make`:

```bash
docker compose -f compose.yaml -f compose.dev.yaml up -d --build --wait
```

- API: `http://localhost:8081/api/v1/...`
- Swagger UI: `http://localhost:8081/swagger-ui.html`
- Health: `http://localhost:8081/actuator/health`

Stop it with `make dev-down` (keeps data) or `make dev-reset` (deletes the dev database).

Run `make` with no arguments to list all targets.

## Running tests and checks

```bash
./gradlew test          # tests (needs Docker running)
./gradlew build         # same as CI: compile, tests, ktlint, detekt, coverage minimum
```

Or via the Makefile:

```bash
make test                       # filter with: make test T='*CharacterTest*'
make lint                       # ktlint + detekt
make format                     # auto-format with ktlint
make coverage                   # HTML report in build/reports/kover/html
```

## Postman

The collection is in `postman/collections/DnDApp`, with environments in `postman/environments` (`dev` → port 8081, `run` → 8082 for `make run`).

## How this project is built

This is an **experiment in AI-assisted development**. Most of the code was written by Claude Code. My role was closer to a tech lead's:

- I defined the **architecture** (hexagonal, with the dependency rules above) and the scope and D&D rules to implement.
- I defined the **quality gates** that the generated code has to pass: the CI pipeline, the 80% coverage minimum, ktlint/detekt and the Konsist architecture tests.
- The agent's working instructions (architecture, testing strategy, domain decisions) are in [`CLAUDE.md`](CLAUDE.md).

What I wanted to find out is whether strict, automated quality gates are enough to keep AI-generated code consistent and maintainable as the project grows.

## Security note

The API has **no authentication on purpose**: it is a single-user project, deployed on my own machine and only reachable through a private network (Tailscale). It binds to `127.0.0.1` only. It is not meant to be exposed to the internet as is.

## Legal

This work includes material taken from the System Reference Document 5.1 ("SRD 5.1") by Wizards of the Coast LLC and available at https://dnd.wizards.com/resources/systems-reference-document. The SRD 5.1 is licensed under the Creative Commons Attribution 4.0 International License available at https://creativecommons.org/licenses/by/4.0/legalcode.

Non-SRD content (most PHB subclasses) is described with original summaries, not the book's text. This project is unofficial and not affiliated with or endorsed by Wizards of the Coast.
