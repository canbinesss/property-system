#!/usr/bin/env bash
set -euo pipefail

backup_dir="${BACKUP_DIR:-./backups/mysql}"
mkdir -p "$backup_dir"
timestamp="$(date +%Y%m%d-%H%M%S)"
file="$backup_dir/property-${timestamp}.sql.gz"

docker compose exec -T mysql mysqldump \
  -uroot -p"${MYSQL_PASSWORD:?MYSQL_PASSWORD is required}" \
  --single-transaction --routines --triggers "${MYSQL_DATABASE:-hr}" \
  | gzip -9 > "$file"

sha256sum "$file" > "$file.sha256"
find "$backup_dir" -type f -name '*.sql.gz' -mtime +14 -delete
find "$backup_dir" -type f -name '*.sha256' -mtime +14 -delete
echo "Created $file"
