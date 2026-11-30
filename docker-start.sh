#!/usr/bin/env bash
# =============================================================================
# docker-start.sh — Enciende Docker y solo los contenedores de este proyecto
# Uso: ./docker-start.sh [--build] [--logs]
# =============================================================================
set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
COMPOSE_FILE="$PROJECT_DIR/docker-compose.yml"
ENV_FILE="$PROJECT_DIR/.env"

if [ ! -f "$COMPOSE_FILE" ]; then
  echo "ERROR: no se encontró $COMPOSE_FILE" >&2
  exit 1
fi

# 1. Verificar que Docker esté instalado y el daemon corriendo
if ! command -v docker >/dev/null 2>&1; then
  echo "ERROR: docker no está instalado" >&2
  exit 1
fi
if ! docker info >/dev/null 2>&1; then
  echo "ERROR: el daemon de Docker no está corriendo. Inicia Docker Desktop o `sudo systemctl start docker`" >&2
  exit 1
fi

# 2. Cargar variables de entorno del .env si existe (no sobrescribe las ya definidas)
if [ -f "$ENV_FILE" ]; then
  # shellcheck disable=SC1090
  set -a; . "$ENV_FILE"; set +a
fi

# 3. Opciones
BUILD=0
LOGS=0
for arg in "$@"; do
  case "$arg" in
    --build) BUILD=1 ;;
    --logs) LOGS=1 ;;
    *) echo "Opción desconocida: $arg" >&2; exit 1 ;;
  esac
done

# 4. Levantar solo los contenedores de este proyecto
echo "==> Levantando contenedores de AetherNet (solo este proyecto)…"
cd "$PROJECT_DIR"
if [ "$BUILD" -eq 1 ]; then
  docker compose up -d --build
else
  docker compose up -d
fi

echo "==> Estado de los contenedores:"
docker compose ps

if [ "$LOGS" -eq 1 ]; then
  echo "==> Logs (últimas 50 líneas, Ctrl+C para salir):"
  docker compose logs --tail=50 -f
fi

echo "==> Listo. Backend FastAPI: http://localhost:8000 | MQTT: localhost:1883 | Postgres: localhost:5432"
