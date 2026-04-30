#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"
CONFIG_FILE="${1:-src/Arquivos/simulacao.txt}"

"${SCRIPT_DIR}/build.sh"

cd "${PROJECT_DIR}"
java -cp out Main "${CONFIG_FILE}"
