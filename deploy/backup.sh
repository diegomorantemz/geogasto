#!/usr/bin/env bash
# Respaldo comprimido de PostgreSQL. Conserva los últimos 7 días.
# Uso: ./deploy/backup.sh
# Cron sugerido (usuario ubuntu):
#   0 3 * * * /home/ubuntu/geogasto/deploy/backup.sh >> /home/ubuntu/geogasto-backups/backup.log 2>&1
set -euo pipefail

cd "$(dirname "$0")/.."

if [[ ! -f .env ]]; then
  echo "No se encontró .env en $(pwd)" >&2
  exit 1
fi

set -a
# shellcheck disable=SC1091
. ./.env
set +a

BACKUP_DIR="${BACKUP_DIR:-$HOME/geogasto-backups}"
mkdir -p "${BACKUP_DIR}"

STAMP="$(date +%Y%m%d-%H%M%S)"
ARCHIVO="${BACKUP_DIR}/geogasto-${STAMP}.sql.gz"

docker compose -f docker-compose.prod.yml exec -T db \
  pg_dump -U "${DB_USER:-geogasto}" "${DB_NAME:-GeoGasto}" | gzip > "${ARCHIVO}"

find "${BACKUP_DIR}" -type f -name 'geogasto-*.sql.gz' -mtime +7 -delete

echo "Respaldo creado: ${ARCHIVO}"
