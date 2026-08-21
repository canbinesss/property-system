#!/usr/bin/env bash
set -euo pipefail

file="${1:?usage: verify-backup.sh backup.sql.gz}"
sha256sum -c "$file.sha256"
gzip -t "$file"
echo "Backup checksum and gzip stream are valid: $file"
