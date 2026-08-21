#!/bin/sh
set -eu

file="${BACKUP_FILE:?BACKUP_FILE must point to a .sql.gz file under /backups/mysql}"
case "$file" in
  /backups/mysql/*.sql.gz) ;;
  *) echo "BACKUP_FILE must stay under /backups/mysql" >&2; exit 2 ;;
esac

sha256sum -c "$file.sha256"
gzip -t "$file"

verify_id="${VERIFY_ID:-$(date +%s)}"
verify_id="$(printf '%s' "$verify_id" | tr -cd 'A-Za-z0-9_')"
test -n "$verify_id"
verify_db="backup_verify_$verify_id"
mysql -h mysql -uroot -p"$MYSQL_ROOT_PASSWORD" -e "CREATE DATABASE \`$verify_db\`;"
cleanup() {
  mysql -h mysql -uroot -p"$MYSQL_ROOT_PASSWORD" -e "DROP DATABASE IF EXISTS \`$verify_db\`;" >/dev/null 2>&1 || true
}
trap cleanup EXIT

gzip -dc "$file" | mysql -h mysql -uroot -p"$MYSQL_ROOT_PASSWORD" "$verify_db"
tables="$(mysql -N -B -h mysql -uroot -p"$MYSQL_ROOT_PASSWORD" -e "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='$verify_db';")"
test "$tables" -gt 0
echo "Backup restore verification passed: $file ($tables tables imported)"
