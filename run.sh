#!/usr/bin/env bash
# =============================================================================
# CarFleet ERP — One-command launcher (NATIVE mode)
#   • MySQL          → runs in Docker (no install needed)
#   • Java app (UI)  → runs natively on macOS for crisp Retina rendering
#                       and the real macOS cursor
#
# Usage:
#   ./run.sh                   start desktop app (back-office)
#   ./run.sh web               start the web server (front-office + back-office)
#   ./run.sh package-installer build a native installer (.dmg / .deb / app-image)
#   ./run.sh stop              stop MySQL
#   ./run.sh logs              MySQL logs
#   ./run.sh db-only           only MySQL, useful when running the app from an IDE
#   ./run.sh build             build the app jar without running
# =============================================================================
set -euo pipefail

APP_NAME="CarFleet ERP"
COMPOSE_FILE="docker-compose.yml"
JAR_PATH="presentation/target/presentation-1.0.0.jar"

RED='\033[0;31m'; GREEN='\033[0;32m'; YELLOW='\033[1;33m'
BLUE='\033[0;34m'; BOLD='\033[1m'; RESET='\033[0m'

info()    { echo -e "${BLUE}[INFO]${RESET}  $*"; }
success() { echo -e "${GREEN}[OK]${RESET}    $*"; }
warn()    { echo -e "${YELLOW}[WARN]${RESET}  $*"; }
error()   { echo -e "${RED}[ERROR]${RESET} $*" >&2; }
banner()  { echo -e "\n${BOLD}${BLUE}$*${RESET}\n"; }

CMD="${1:-start}"

# ── Sub-commands ──────────────────────────────────────────────────────────────
case "$CMD" in
  stop)
    info "Stopping MySQL…"
    docker compose -f "$COMPOSE_FILE" stop db || true
    success "Stopped."
    exit 0
    ;;
  logs)
    docker compose -f "$COMPOSE_FILE" logs -f db
    exit 0
    ;;
  db-only)
    docker compose -f "$COMPOSE_FILE" up -d db
    success "MySQL is up on localhost:3307"
    exit 0
    ;;
  build)
    info "Building the application jar…"
    mvn -pl presentation -am clean package -DskipTests -q
    success "Built: $JAR_PATH"
    exit 0
    ;;
  package-installer)
    info "Building installer for current platform with jpackage…"

    if ! command -v jpackage &>/dev/null; then
      error "jpackage not found (ships with JDK 14+). java -version → $(java -version 2>&1 | head -1)"
      exit 1
    fi

    mvn -pl presentation -am clean package -DskipTests -q
    success "JAR built."

    OS_NAME="$(uname -s)"
    case "$OS_NAME" in
      Darwin)  PKG_TYPE="dmg" ;;
      Linux)   PKG_TYPE="deb" ;;
      *)       PKG_TYPE="app-image" ;;
    esac
    info "Target installer: $PKG_TYPE"

    OUT_DIR="dist/installer"
    rm -rf "$OUT_DIR"
    mkdir -p "$OUT_DIR"

    # Pick the right native icon for this OS
    case "$OS_NAME" in
      Darwin)  ICON_FILE="presentation/src/main/resources/icons/carfleet.icns" ;;
      Linux)   ICON_FILE="presentation/src/main/resources/icons/carfleet.png"  ;;
      *)       ICON_FILE="presentation/src/main/resources/icons/carfleet.ico"  ;;
    esac
    ICON_OPT=""
    [ -f "$ICON_FILE" ] && ICON_OPT="--icon $ICON_FILE"

    # macOS-specific extras: bundle identifier + a name without spaces for
    # codesign (jpackage does ad-hoc signing and chokes on paths with spaces
    # on Apple Silicon).
    MAC_OPTS=""
    if [[ "$OS_NAME" == "Darwin" ]]; then
      MAC_OPTS=(--mac-package-name "CarFleetERP" --mac-package-identifier "com.carrental.erp")
    fi

    jpackage \
      --type "$PKG_TYPE" \
      --name "CarFleet ERP" \
      --app-version "1.0.0" \
      --vendor "CarFleet ERP S.L." \
      --description "Sistema de Gestion de Alquileres de Vehiculos" \
      --copyright "(c) 2026 CarFleet ERP" \
      --input  "presentation/target" \
      --main-jar "presentation-1.0.0.jar" \
      --main-class "com.carrental.presentation.Launcher" \
      --dest "$OUT_DIR" \
      $ICON_OPT \
      "${MAC_OPTS[@]}" \
      --java-options "-Dprism.lcdtext=true" \
      --java-options "-Duser.language=es" \
      --java-options "-Duser.country=ES" \
      --java-options "-Dfile.encoding=UTF-8"

    success "Installer generated in $OUT_DIR/"
    ls -lh "$OUT_DIR/"
    exit 0
    ;;
  web)
    info "Starting MySQL + MailHog…"
    docker compose -f "$COMPOSE_FILE" up -d db mail
    info "Waiting for MySQL…"
    for i in {1..40}; do
      if docker compose -f "$COMPOSE_FILE" exec -T db \
            mysqladmin ping -u carfleet -pcarfleet_pass_2024 -h localhost --silent &>/dev/null; then
        success "MySQL is ready (localhost:3307)."; break
      fi
      printf "."; sleep 1
      [[ $i -eq 40 ]] && { echo ""; error "MySQL did not become healthy in time."; exit 1; }
    done
    info "Building web server…"
    mvn -pl server -am clean package -DskipTests -q

    # Detect LAN IP so the user can connect from mobile (same Wi-Fi)
    LAN_IP="$(ipconfig getifaddr en0 2>/dev/null || ipconfig getifaddr en1 2>/dev/null || hostname -I 2>/dev/null | awk '{print $1}')"

    echo ""
    echo -e "${BOLD}${GREEN}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${RESET}"
    echo -e "${BOLD}  CarFleet web server is running${RESET}"
    echo -e "${BOLD}${GREEN}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${RESET}"
    echo ""
    echo -e "  ${BOLD}Desde este Mac:${RESET}"
    echo -e "    http://localhost:8080/"
    echo ""
    if [ -n "$LAN_IP" ]; then
      echo -e "  ${BOLD}Desde tu móvil/tablet (misma Wi-Fi):${RESET}"
      echo -e "    ${BOLD}${BLUE}http://${LAN_IP}:8080/${RESET}"
      echo ""
      echo -e "    Front-office público : http://${LAN_IP}:8080/public/"
      echo -e "    Login empleados      : http://${LAN_IP}:8080/login"
      echo -e "    Bandeja de email     : http://localhost:8025  (MailHog)"
      echo ""
      echo -e "    Si la primera vez no carga: macOS puede pedir permiso de"
      echo -e "    Firewall — pulsa ${BOLD}Permitir${RESET}."
    else
      warn "No pude detectar la IP de la Wi-Fi automáticamente."
      echo -e "  Ejecuta ${BOLD}ifconfig | grep 'inet '${RESET} para verla."
    fi
    echo ""
    echo -e "  Ctrl-C para parar el servidor."
    echo -e "${GREEN}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${RESET}"
    echo ""

    java -jar server/target/server-1.0.0.jar
    exit 0
    ;;
  start|"")  ;; # fall through
  *)
    error "Unknown command: $CMD"
    echo "Usage: ./run.sh [start|stop|logs|db-only|build]"
    exit 1
    ;;
esac

banner "🚗  ${APP_NAME} — Native Mode"

# ── Preflight: Java & Maven ───────────────────────────────────────────────────
if ! command -v java &>/dev/null; then
  error "Java is not installed."
  echo ""
  echo "  Install JDK 21 with:"
  echo -e "    ${BOLD}brew install --cask temurin@21${RESET}"
  echo "  or download from https://adoptium.net"
  exit 1
fi

JAVA_MAJOR=$(java -version 2>&1 | awk -F'\"' '/version/ {print $2}' | cut -d. -f1)
if [[ "$JAVA_MAJOR" -lt 21 ]]; then
  error "Java 21 or newer is required (found $JAVA_MAJOR)."
  echo "  Install with: brew install --cask temurin@21"
  exit 1
fi
success "Java $(java -version 2>&1 | head -1 | awk -F'\"' '{print $2}') detected"

if ! command -v mvn &>/dev/null; then
  error "Maven is not installed."
  echo "  Install with: ${BOLD}brew install maven${RESET}"
  exit 1
fi
success "Maven $(mvn -v | head -1 | awk '{print $3}') detected"

# ── Preflight: Docker ─────────────────────────────────────────────────────────
if ! command -v docker &>/dev/null; then
  error "Docker is not installed (needed for MySQL only)."
  exit 1
fi
if ! docker info &>/dev/null; then
  error "Docker daemon is not running. Please start Docker Desktop."
  exit 1
fi
success "Docker is running"

# ── Start MySQL ───────────────────────────────────────────────────────────────
info "Starting MySQL container…"
docker compose -f "$COMPOSE_FILE" up -d db

info "Waiting for MySQL to be ready…"
for i in {1..40}; do
  if docker compose -f "$COMPOSE_FILE" exec -T db \
        mysqladmin ping -u carfleet -pcarfleet_pass_2024 -h localhost --silent &>/dev/null; then
    success "MySQL is ready (localhost:3307)."
    break
  fi
  printf "."
  sleep 1
  [[ $i -eq 40 ]] && { echo ""; error "MySQL did not become healthy in time."; exit 1; }
done

# ── Build the app ─────────────────────────────────────────────────────────────
NEEDS_BUILD=true
if [ -f "$JAR_PATH" ]; then
  # Quick freshness check: rebuild only if source is newer than jar
  if ! find core/src infrastructure/src presentation/src -newer "$JAR_PATH" -type f 2>/dev/null | grep -q .; then
    NEEDS_BUILD=false
    success "Using cached build: $JAR_PATH"
  fi
fi

if $NEEDS_BUILD; then
  info "Building the application (Maven)…"
  mvn -pl presentation -am clean package -DskipTests -q
  success "Built: $JAR_PATH"
fi

# ── Run the app natively ──────────────────────────────────────────────────────
info "Launching ${APP_NAME}…"
echo ""
echo -e "  ${BOLD}The application window will open shortly.${RESET}"
echo -e "  Close the window to stop. MySQL will keep running."
echo -e "  Run ${BOLD}./run.sh stop${RESET} to stop MySQL too."
echo ""

# Run with macOS-friendly JVM flags for sharper rendering
java \
  -Dprism.lcdtext=true \
  -Dprism.text=t2k \
  -Dprism.allowhidpi=true \
  -Dapple.awt.application.appearance=system \
  -Duser.language=es \
  -Duser.country=ES \
  -Dfile.encoding=UTF-8 \
  -Dstdout.encoding=UTF-8 \
  -Dstderr.encoding=UTF-8 \
  -jar "$JAR_PATH"
