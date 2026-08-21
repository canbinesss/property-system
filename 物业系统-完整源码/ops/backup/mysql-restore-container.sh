#!/bin/sh
set -eu

file="${BACKUP_FILE:?BACKUP_FILE must point to a .sql.gz file under /backups/mysql}"
case "$file" in
  /backups/mysql/*.sql.gz) ;;
  *) echo "BACKUP_FILE must stay under /backups/mysql" >&2; exit 2 ;;
esac

sha256sum -c "$file.sha256"
gzip -t "$file"
gzip -dc "$file" | mysql -h mysql -uroot -p"$MYSQL_ROOT_PASSWORD" "$MYSQL_DATABASE"
echo "Restored $file into $MYSQL_DATABASE"
