# CarFleet ERP

> Full-stack Java ERP for a car rental company based in the Canary Islands.
> Native desktop app + responsive web (front-office público + back-office) +
> MailHog · Spanish UI · EUR · IGIC 7% · RGPD-ready.

![Stack](https://img.shields.io/badge/Java-21%20LTS-orange)
![Spring](https://img.shields.io/badge/Spring%20Boot-3.4-green)
![JavaFX](https://img.shields.io/badge/JavaFX-21-blue)
![MySQL](https://img.shields.io/badge/MySQL-8.3-blue)
![Bootstrap](https://img.shields.io/badge/Bootstrap-5.3-purple)

---

## Table of contents

- [What is this](#what-is-this)
- [Architecture](#architecture)
- [Quick start](#quick-start)
- [Commands cheat-sheet](#commands-cheat-sheet)
- [Default credentials](#default-credentials)
- [Modules and roles](#modules-and-roles)
- [Web client](#web-client)
- [Email (MailHog)](#email-mailhog)
- [Native installers](#native-installers-dmg--msi--deb)
- [Documentation](#documentation)
- [Project layout](#project-layout)
- [Configuration](#configuration)
- [Troubleshooting](#troubleshooting)

---

## What is this

CarFleet ERP is a complete enterprise management system designed for car
rental businesses operating in the Canary Islands. It covers fleet
management, reservations, billing (with IGIC tax), CRM, vehicle
maintenance and user administration.

It ships **two synchronised clients** on top of one MySQL database:

| Client | Audience | When to use |
|---|---|---|
| **JavaFX desktop** | Branch managers, counter agents | Daily back-office, dense UI, keyboard-friendly |
| **Spring web** | Anyone with a browser (phone, tablet, PC) | On-the-go consultation; **public reservations with payment** for customers |

Both clients read and write the same data — a booking made online from a
phone shows up instantly in the desktop app.

## Architecture

**Hexagonal architecture** (Ports & Adapters), 4 Maven modules:

```
car-rental-erp/
├── core/            ← pure Java domain, NO framework dependencies
│   ├── domain/      ←   entities, enums, Locations, value objects
│   ├── ports/       ←   repository interfaces (XxxRepository)
│   ├── security/    ←   PasswordEncoder port
│   └── services/    ←   business rules
├── infrastructure/  ← Spring Boot + JPA + BCrypt + MySQL config
├── presentation/    ← JavaFX 21 desktop client
└── server/          ← Spring MVC web client (Thymeleaf + Bootstrap 5)
```

The `core` module is the source of truth. It contains zero Spring, JPA or
Hibernate imports — that's deliberate. Both clients depend on
`infrastructure`, which depends on `core`. This means the same business
rules drive both UIs, and you can swap MySQL, Spring or JavaFX without
touching domain logic.

**Highlights**

- Strict SOLID with constructor injection
- BCrypt password hashing (cost 10)
- Spring Security on the web; custom `UserSession` bean on the desktop
- Compile-time `EnumSet<Permission>` role matrix
- RGPD/LOPDGDD compliance (consent gates, privacy policy, audit-friendly schema)
- Spanish locale end-to-end (charset `utf8mb4`, timezone `Atlantic/Canary`,
  date format `DD/MM/YYYY`, EUR currency, IGIC 7%)
- Native installers via `jpackage` — end user does **not** need Java installed
- One-command launcher (`./run.sh`)

## Quick start

```bash
git clone <repo-url>
cd car-rental-erp
./run.sh
```

The script:

1. Verifies **Java 21+**, **Maven** and **Docker** are installed
2. Starts **MySQL** in Docker on port 3307
3. Builds the desktop JAR (only when sources changed)
4. Launches the JavaFX app **natively** for proper Retina rendering and a real macOS cursor

### Prerequisites (macOS)

```bash
brew install --cask temurin@21
brew install maven
# Docker Desktop from https://docker.com
```

## Commands cheat-sheet

| Command | What it does |
|---|---|
| `./run.sh` | Start MySQL + launch the **desktop** app |
| `./run.sh web` | Start MySQL + MailHog + the **web server** at `http://localhost:8080` |
| `./run.sh package-installer` | Build a **native installer** for the current OS (`.dmg`, `.deb`, app-image) into `dist/installer/` |
| `./run.sh build` | Compile the desktop JAR without running |
| `./run.sh db-only` | Start only MySQL (useful when running the app from an IDE) |
| `./run.sh logs` | Tail MySQL container logs |
| `./run.sh stop` | Stop the MySQL container |

## Default credentials

On the very first boot, the database is seeded with four sample users —
one per role. Change them immediately from the **Users** module.

```
admin    / admin123       Administrador  (full access)
gerente  / gerente123     Gerente        (all business modules)
agente   / agente123      Agente         (counter staff)
mecanico / mecanico123    Mecánico       (workshop staff)
```

## Modules and roles

The system has seven functional modules, gated by a compile-time
permission matrix:

| Module          | Admin | Gerente | Agente | Mecánico |
|-----------------|:-:|:-:|:-:|:-:|
| Dashboard       | ✓ | ✓ | ✓ | ✓ |
| Fleet (view)    | ✓ | ✓ | ✓ | ✓ |
| Fleet (manage)  | ✓ | ✓ | – | – |
| Reservations    | ✓ | ✓ | ✓ | – |
| Billing (view)  | ✓ | ✓ | ✓ | – |
| Billing (manage)| ✓ | ✓ | – | – |
| CRM             | ✓ | ✓ | ✓ | – |
| Maintenance     | ✓ | ✓ | – | ✓ |
| Users           | ✓ | – | – | – |

## Web client

The same data is exposed through a Spring Boot web app:

```bash
./run.sh web      # → http://localhost:8080
```

| URL | Access | Purpose |
|---|---|---|
| `/public/` | Public | Landing page — featured fleet |
| `/public/catalogo` | Public | Searchable catalogue with date + category filters |
| `/public/reservar/{id}` | Public | End-to-end booking with simulated payment |
| `/public/reserva/{number}` | Public | Booking confirmation page |
| `/public/privacidad` | Public | LOPD/RGPD privacy policy |
| `/login` | Public | Staff login |
| `/dashboard`, `/fleet`, `/reservations`, `/customers`, `/billing`, `/maintenance`, `/users` | Authenticated | Back-office (role-gated) |

**Mobile-first** with Bootstrap 5. Tested from phone/tablet on the local
network — find your Mac's LAN IP printed by `./run.sh web` and open it
from any device on the same Wi-Fi.

## Email (MailHog)

The `web` profile spins up [MailHog](https://github.com/mailhog/MailHog) in
Docker. Every transactional email (currently the public-reservation
confirmation) is captured at `http://localhost:8025` instead of being
sent for real.

To send real emails in production, override these env vars (Spring picks
them up automatically):

```bash
export SPRING_MAIL_HOST=smtp.sendgrid.net
export SPRING_MAIL_PORT=587
export SPRING_MAIL_USERNAME=apikey
export SPRING_MAIL_PASSWORD=SG.xxx
export SPRING_MAIL_PROPERTIES_MAIL_SMTP_STARTTLS_ENABLE=true
export APP_MAIL_FROM=reservas@tudominio.es
```

## Native installers (`.dmg` / `.msi` / `.deb`)

```bash
./run.sh package-installer
```

Generates a native installer into `dist/installer/` using `jpackage`.
The installer embeds an OpenJDK 21 runtime, so the end user does **not**
need Java installed.

| Host OS | Output |
|---|---|
| macOS   | `CarFleet ERP-1.0.0.dmg` |
| Linux   | `carfleet-erp_1.0.0_amd64.deb` |
| Other   | `app-image/` folder ready to ship |

On macOS the icon (`presentation/src/main/resources/icons/carfleet.icns`)
is bundled automatically. Because the app isn't signed with an Apple
Developer ID, end users must right-click → **Open** the first time to
bypass Gatekeeper.

## Documentation

The `docs/` folder contains the academic deliverables — printable
project documentation as required by the *Sistemas de Gestión
Empresarial* coursework:

| File | What's in it |
|---|---|
| `CarFleet-ERP-Documentacion-v2.docx` | Memoria descriptiva · Memoria técnica · Pliego de condiciones · Presupuesto · Planimetría |
| `CarFleet-ERP-Manual-Usuario.docx` | Step-by-step user manual divided by module + role + web client (Markdown source `06-manual-usuario.md`) |
| `CarFleet-ERP-Manual-Usuario.pdf` | Same user manual exported to PDF with screenshots |
| `00-indice.md` … `07-lopd-rgpd.md` | Original Markdown sources |
| `build-docx.py` / `build-doc-v2.py` / `build-manual.py` | Scripts that regenerate the `.docx` from scratch |
| `build-pdf.sh` | Builds a single combined PDF from the Markdown sources (requires Pandoc + LaTeX) |

## Project layout

```
car-rental-erp/
├── core/                   ← domain · ports · services (no frameworks)
├── infrastructure/         ← Spring Boot config · JPA · BCrypt · MySQL
├── presentation/           ← JavaFX 21 desktop client
│   └── src/main/resources/
│       ├── fxml/           ←   FXML views (one per module)
│       ├── css/            ←   AtlantaFX-based custom theme
│       └── icons/          ←   .icns for jpackage
├── server/                 ← Spring MVC web server
│   └── src/main/resources/
│       ├── templates/      ←   Thymeleaf views (back-office + /public + email)
│       └── static/         ←   custom CSS + vehicle images
├── docs/                   ← project documentation (memoria, pliego, manual...)
├── dist/installer/         ← generated by `./run.sh package-installer`
├── .env                    ← DB credentials, ports
├── docker-compose.yml      ← MySQL + MailHog services
├── Dockerfile              ← optional fully-dockerised build
├── pom.xml                 ← parent POM (Maven multi-module)
└── run.sh                  ← one-command launcher (start/web/build/installer/…)
```

## Configuration

All knobs live in [`.env`](.env): DB credentials, MySQL host port,
charset, timezone, etc. The MySQL volume persists between runs — wipe
with `docker compose down -v` if you ever want to reset to the seed
data.

To deploy in production:

1. Edit `.env` with real DB credentials (don't commit them)
2. Set `SPRING_MAIL_*` env vars to point to a real SMTP
3. Front the web with Nginx + Let's Encrypt for HTTPS
4. Daily encrypted `mysqldump` backup via cron (see docs §3.2)

## Troubleshooting

| Symptom | Likely cause / fix |
|---|---|
| App opens then immediately closes | Docker isn't running. Start Docker Desktop, then `./run.sh db-only` and re-launch. |
| `Could not bind to port 3307` | Another MySQL is on 3307. Change `DB_PORT` in `.env`. |
| `Could not bind to port 8080` | Another service uses 8080. Change `server.port` in `server/src/main/resources/application.properties`. |
| Web page says "no se pudo crear la reserva" | Check `./run.sh logs` for the actual SQL error. Most often: the vehicle is already booked in those dates. |
| "ERP no se puede abrir porque proviene de un desarrollador no identificado" | Right-click the app → **Open**. Once accepted, macOS remembers it. |
| Native build fails with `No space left on device` | `jpackage` needs ~500 MB free in `/tmp` and `dist/`. Clean up disk space. |
| `LazyInitializationException` | Should not happen after the entity fetch-mode tuning. Report as a bug with the full stack trace. |

---

CarFleet ERP · v1.0 · Built for the *Sistemas de Gestión Empresarial*
module · Salesianos La Cuesta · Mayo de 2026.
