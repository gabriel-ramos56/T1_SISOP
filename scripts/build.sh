#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"

SRC_DIR="${PROJECT_DIR}/src"
OUT_DIR="${PROJECT_DIR}/out"

mkdir -p "${OUT_DIR}"

javac -d "${OUT_DIR}" "${SRC_DIR}"/*.java

echo "Build concluído em: ${OUT_DIR}"
