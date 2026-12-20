#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ENV_FILE="${ROOT_DIR}/ms-frontend/.env"

if [[ -n "${CODESPACE_NAME:-}" && -n "${GITHUB_CODESPACES_PORT_FORWARDING_DOMAIN:-}" ]]; then
  BACKEND_URL="https://${CODESPACE_NAME}-8080.${GITHUB_CODESPACES_PORT_FORWARDING_DOMAIN}"
else
  BACKEND_URL="${APP_BACKEND_URL:-http://localhost:8080}"
fi

TMP_FILE="$(mktemp)"
if [[ -f "${ENV_FILE}" ]]; then
  awk '$0 !~ /^VITE_API_BASE_URL=/' "${ENV_FILE}" > "${TMP_FILE}"
fi
printf 'VITE_API_BASE_URL=%s/api\n' "${BACKEND_URL}" >> "${TMP_FILE}"
mv "${TMP_FILE}" "${ENV_FILE}"
printf 'Updated ms-frontend/.env with the backend API URL.\n'
