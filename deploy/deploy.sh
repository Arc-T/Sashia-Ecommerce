#!/usr/bin/env bash
set -euo pipefail

RELEASE_JAR="${1:?Usage: deploy.sh <jar-filename>}"
APP_DIR="/opt/sashia"
RELEASES_DIR="${APP_DIR}/releases"
BACKUPS_DIR="${APP_DIR}/backups"
CURRENT_LINK="${APP_DIR}/current.jar"
NEW_JAR="${RELEASES_DIR}/${RELEASE_JAR}"
SERVICE_NAME="sashia"
ENV_FILE="/etc/sashia/sashia.env"
HEALTH_URL="http://127.0.0.1:8080/actuator/health"
KEEP_RELEASES=5
KEEP_BACKUPS=14

if [[ ! -f "$NEW_JAR" ]]; then
  echo "ERROR: Release JAR not found: $NEW_JAR"
  exit 1
fi

# 1. Pre-deploy PostgreSQL backup (safety net before Liquibase runs)
mkdir -p "$BACKUPS_DIR"
if [[ -r "$ENV_FILE" ]]; then
  set -a
  # shellcheck disable=SC1090
  source "$ENV_FILE"
  set +a
fi

if [[ -z "${DB_NAME:-}" && -n "${DB_URL:-}" ]]; then
  DB_NAME="${DB_URL##*/}"
  DB_NAME="${DB_NAME%%\?*}"
fi

if [[ -n "${DB_NAME:-}" && -n "${DB_USERNAME:-}" && -n "${DB_PASSWORD:-}" ]]; then
  BACKUP_FILE="${BACKUPS_DIR}/pre-deploy-$(date +%Y%m%d-%H%M%S).sql.gz"
  echo "Creating PostgreSQL backup: $BACKUP_FILE"
  PGPASSWORD="$DB_PASSWORD" pg_dump -h 127.0.0.1 -U "$DB_USERNAME" "$DB_NAME" | gzip > "$BACKUP_FILE"
  ls -1t "${BACKUPS_DIR}"/pre-deploy-*.sql.gz 2>/dev/null | tail -n +$((KEEP_BACKUPS + 1)) | xargs -r rm -f
fi

# 2. Remember previous release for automatic rollback
PREV_JAR=""
if [[ -L "$CURRENT_LINK" ]]; then
  PREV_JAR="$(readlink -f "$CURRENT_LINK" || true)"
fi

# 3. Atomically swap symlink and restart systemd service
echo "Activating release: $NEW_JAR"
ln -sfn "$NEW_JAR" "$CURRENT_LINK"
sudo systemctl restart "$SERVICE_NAME"

# 4. Health check (wait up to 60s)
echo "Waiting for health check at $HEALTH_URL ..."
HEALTHY=false
for i in $(seq 1 30); do
  if curl -fsS --max-time 2 "$HEALTH_URL" | grep -q '"status":"UP"'; then
    HEALTHY=true
    break
  fi
  sleep 2
done

if [[ "$HEALTHY" != "true" ]]; then
  echo "ERROR: New release failed health check!"
  sudo journalctl -u "$SERVICE_NAME" -n 50 --no-pager || true

  if [[ -n "$PREV_JAR" && -f "$PREV_JAR" ]]; then
    echo "Rolling back to previous release: $PREV_JAR"
    ln -sfn "$PREV_JAR" "$CURRENT_LINK"
    sudo systemctl restart "$SERVICE_NAME"
  fi
  exit 1
fi

echo "Deployment succeeded! Active release: $(readlink -f "$CURRENT_LINK")"

# 5. Keep only the latest N release JARs (never delete the active one)
ACTIVE_JAR="$(readlink -f "$CURRENT_LINK")"
ls -1t "${RELEASES_DIR}"/backend-*.jar 2>/dev/null | tail -n +$((KEEP_RELEASES + 1)) | while read -r old; do
  if [[ "$old" != "$ACTIVE_JAR" ]]; then
    rm -f "$old"
  fi
done
