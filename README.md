# CarFleet ERP

Full-stack Java desktop ERP for a car rental company based in the Canary Islands. Spanish UI, EUR pricing, IGIC 7% taxation.

## Stack

- **Java 21**, Maven multi-module
- **Backend** — Spring Boot 3.4 + Spring Data JPA + MySQL 8
- **Frontend** — JavaFX 21 + AtlantaFX (Primer Light) + Ikonli FontAwesome 5
- **Auth** — BCrypt + role-based permissions
- **Architecture** — Hexagonal (core / infrastructure / presentation), strict SOLID

## Modules

Dashboard · Fleet Management · Reservations · Billing & Invoicing (IGIC) · CRM · Maintenance · Users

## Roles

| Role | Access |
|---|---|
| `admin` | Everything, including user management |
| `gerente` | All business modules, no user management |
| `agente` | Reservations + CRM (manage); Fleet + Billing (read-only) |
| `mecanico` | Maintenance + Fleet (read-only) |

## Run

```bash
./run.sh
```

The script:
1. Verifies Java 21+, Maven and Docker are installed
2. Starts MySQL in Docker (port 3307)
3. Builds the JAR (only when sources changed)
4. Launches the JavaFX app natively for proper Retina rendering and the macOS cursor

### Other commands

```bash
./run.sh stop      # stop MySQL
./run.sh logs      # tail MySQL logs
./run.sh db-only   # only MySQL, useful when running the app from an IDE
./run.sh build     # rebuild the jar without running
```

## First-run credentials

Printed in the console on first boot. Change them from the Users module afterwards.

```
admin    / admin123       Administrador
gerente  / gerente123     Gerente
agente   / agente123      Agente de Mostrador
mecanico / mecanico123    Mecánico
```

## Prerequisites (macOS)

```bash
brew install --cask temurin@21
brew install maven
# Docker Desktop from https://docker.com
```

## Project layout

```
car-rental-erp/
├── core/            # Domain, ports, services — zero framework deps
├── infrastructure/  # Spring Boot, JPA repos, BCrypt, MySQL
├── presentation/    # JavaFX app, FXML, CSS, controllers
├── docker-compose.yml
├── Dockerfile
└── run.sh
```

## Configuration

All credentials live in [`.env`](.env). DB charset is `utf8mb4`, timezone `Atlantic/Canary`. The MySQL volume persists between runs — wipe with `docker compose down -v` to reset.
