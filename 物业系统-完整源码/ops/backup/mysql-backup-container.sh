#!/bin/sh
set -eu

backup_dir="${BACKUP_DIR:-/backups/mysql}"
mkdir -p "$backup_dir"

while :; do
  timestamp="$(date +%Y%m%d-%H%M%S)"
  file="$backup_dir/property-${timestamp}.sql.gz"
  mysqldump -h mysql -uroot -p"$MYSQL_ROOT_PASSWORD" \
    --single-transaction --routines --triggers "$MYSQL_DATABASE" \
    | gzip -9 > "$file"
  sha256sum "$file" > "$file.sha256"
  find "$backup_dir" -type f -name '*.sql.gz' -mtime +14 -delete
  find "$backup_dir" -type f -name '*.sha256' -mtime +14 -delete
  echo "Created $file"
  sleep "${BACKUP_INTERVAL_SECONDS:-86400}"
done
