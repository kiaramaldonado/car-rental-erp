# syntax=docker/dockerfile:1.7
# ─────────────────────────────────────────────────────────────────────────────
# Stage 1 — Build
#   Uses BuildKit's persistent cache mount for the Maven local repository.
#   Dependencies are never re-downloaded between builds, even when sources change.
# ─────────────────────────────────────────────────────────────────────────────
# Pin to linux/amd64 — OpenJFX 21.0.2 has reliable Linux x86_64 binaries on
# Maven Central; the linux-aarch64 classifier is incomplete for some submodules.
# On Apple Silicon, Docker Desktop runs this under Rosetta automatically.
FROM --platform=linux/amd64 maven:3.9.6-eclipse-temurin-21 AS builder

WORKDIR /build

# Copy the entire project (POMs + sources)
COPY pom.xml                    ./
COPY core/                      core/
COPY infrastructure/            infrastructure/
COPY presentation/              presentation/

# --mount=type=cache persists /root/.m2 in a BuildKit cache volume.
# It is NOT baked into the image — it lives on the builder host and is reused
# on every subsequent build, making rebuilds fast even after source changes.
RUN --mount=type=cache,target=/root/.m2 \
    mvn clean package \
      -pl presentation -am \
      -DskipTests \
      --no-transfer-progress

# ─────────────────────────────────────────────────────────────────────────────
# Stage 2 — Runtime
#   Slim JRE (Ubuntu Jammy) + the native libraries JavaFX needs on Linux.
# ─────────────────────────────────────────────────────────────────────────────
FROM --platform=linux/amd64 eclipse-temurin:21-jre-jammy

RUN apt-get update && apt-get install -y --no-install-recommends \
        libgl1 \
        libglx0 \
        mesa-utils \
        libgtk-3-0 \
        libxxf86vm1 \
        libxss1 \
        libxt6 \
        libxtst6 \
        libxrender1 \
        libxrandr2 \
        fontconfig \
        fonts-dejavu-core \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app

COPY --from=builder /build/presentation/target/presentation-1.0.0.jar app.jar

ENV DISPLAY=:0

ENTRYPOINT ["java", "-Djava.awt.headless=false", "-jar", "app.jar"]
