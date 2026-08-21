#!/usr/bin/env bash
set -euo pipefail

file="${1:?usage: mysql-restore.sh backup.sql.gz}"
sha256sum -c "$file.sha256"
gzip -dc "$file" | docker compose exec -T mysql mysql \
  -uroot -p"${MYSQL_PASSWORD:?MYSQL_PASSWORD is required}" "${MYSQL_DATABASE:-hr}"
echo "Restored $file"
