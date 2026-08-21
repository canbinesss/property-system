# Backup Runbook

The scripts in this directory are intentionally explicit and recoverable:

```bash
export MYSQL_PASSWORD='your-password'
export MYSQL_DATABASE='hr'
./mysql-backup.sh
./verify-backup.sh ./backups/mysql/property-YYYYmmdd-HHMMSS.sql.gz
./mysql-restore.sh ./backups/mysql/property-YYYYmmdd-HHMMSS.sql.gz
```

Run `mysql-backup.sh` from cron or CI at least daily. Copy the generated SQL and
checksum files to storage outside the Docker host. A restore drill must use a
temporary database or staging Compose project; never test by overwriting the
production database.

The Compose restore runner is disabled by default and requires the `restore`
profile. In a staging project, run:

```bash
BACKUP_FILE=/backups/mysql/property-YYYYmmdd-HHMMSS.sql.gz \
  docker compose --profile restore run --rm mysql-restore
```

To verify that a backup can actually be imported, use the isolated `verify`
profile. It imports into a temporary database and removes it on exit:

```bash
BACKUP_FILE=/backups/mysql/property-YYYYmmdd-HHMMSS.sql.gz \
  docker compose --profile verify run --rm mysql-backup-verify
```
