#!/usr/bin/env bash
# Genera la presentación de Estadística en un entorno virtual aislado.
# Evita el error "externally-managed-environment" de PEP 668 y funciona
# desde cualquier directorio.
#
#   ./estadistica/presentacion/generar.sh

set -euo pipefail

HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
VENV="$HERE/.venv"

if [ ! -x "$VENV/bin/python" ]; then
    echo "Creando entorno virtual en $VENV ..."
    python3 -m venv "$VENV"
fi

if ! "$VENV/bin/python" -c "import pptx" >/dev/null 2>&1; then
    echo "Instalando python-pptx ..."
    "$VENV/bin/pip" install --quiet --upgrade pip
    "$VENV/bin/pip" install --quiet -r "$HERE/requirements.txt"
fi

echo "Generando presentación ..."
"$VENV/bin/python" "$HERE/generar_presentacion.py" "$@"
