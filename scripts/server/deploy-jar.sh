#!/usr/bin/env bash
set -euo pipefail

# Atomic JAR deployment with health check, auto-rollback, and release pruning.
# Usage: sudo /srv/scripts/deploy-jar.sh <project> <component> <jar-filename> [port] [health-path]

if [[ $EUID -ne 0 ]]; then
    echo "ERROR: Run this script with sudo." >&2
    exit 1
fi

if [[ $# -lt 3 ]]; then
    echo "Usage: sudo $0 <project> <component> <jar-filename> [port] [health-path]" >&2
    exit 1
fi

PROJECT="$1"
COMPONENT="$2"
JAR_NAME="$(basename "$3")"
PORT="${4:-}"
HEALTH_PATH="${5:-/actuator/health}"
KEEP_RELEASES="${KEEP_RELEASES:-3}"

SRV_DIR="/srv/${PROJECT}/${COMPONENT}"
RELEASES_DIR="${SRV_DIR}/releases"
NEW_JAR="${RELEASES_DIR}/${JAR_NAME}"
CURRENT_LINK="${SRV_DIR}/current.jar"
SERVICE_NAME="${PROJECT}-${COMPONENT}.service"

if [[ ! -f "${NEW_JAR}" ]]; then
    echo "ERROR: Release JAR not found: ${NEW_JAR}" >&2
    exit 1
fi

# Auto-detect port from systemd unit if not supplied
if [[ -z "${PORT}" ]]; then
    PORT="$(grep -oP '(?<=--server\.port=)\d+' "/etc/systemd/system/${SERVICE_NAME}" 2>/dev/null || true)"
fi

PREVIOUS_JAR=""
if [[ -L "${CURRENT_LINK}" ]]; then
    PREVIOUS_JAR="$(readlink -f "${CURRENT_LINK}" || true)"
fi

chown root:apps "${NEW_JAR}"
chmod 640 "${NEW_JAR}"

echo "==> Switching ${CURRENT_LINK} -> ${NEW_JAR}"
ln -sfn "${NEW_JAR}" "${CURRENT_LINK}"

echo "==> Restarting ${SERVICE_NAME}..."
systemctl restart "${SERVICE_NAME}"

HEALTH_OK=false
if [[ -n "${PORT}" ]]; then
    HEALTH_URL="http://127.0.0.1:${PORT}${HEALTH_PATH}"
    echo "==> Waiting for health check at ${HEALTH_URL} (up to 60s)..."
    for _ in $(seq 1 30); do
        if curl -fsS --max-time 2 "${HEALTH_URL}" >/dev/null 2>&1; then
            HEALTH_OK=true
            break
        fi
        if ! systemctl is-active --quiet "${SERVICE_NAME}"; then
            break
        fi
        sleep 2
    done
else
    sleep 3
    if systemctl is-active --quiet "${SERVICE_NAME}"; then
        HEALTH_OK=true
    fi
fi

if [[ "${HEALTH_OK}" != "true" ]]; then
    echo "ERROR: Deployment failed health check!" >&2
    journalctl -u "${SERVICE_NAME}" -n 40 --no-pager >&2 || true

    if [[ -n "${PREVIOUS_JAR}" && -f "${PREVIOUS_JAR}" && "${PREVIOUS_JAR}" != "${NEW_JAR}" ]]; then
        echo "==> Rolling back to ${PREVIOUS_JAR}..." >&2
        ln -sfn "${PREVIOUS_JAR}" "${CURRENT_LINK}"
        systemctl restart "${SERVICE_NAME}" || true
    fi
    exit 1
fi

echo "==> Health check passed! Pruning old releases (keeping last ${KEEP_RELEASES})..."
mapfile -t OLD_JARS < <(ls -1t "${RELEASES_DIR}"/*.jar 2>/dev/null | tail -n +"$((KEEP_RELEASES + 1))" || true)
for jar in "${OLD_JARS[@]}"; do
    [[ "${jar}" == "$(readlink -f "${CURRENT_LINK}")" ]] && continue
    rm -f "${jar}"
    echo "    Removed old release: $(basename "${jar}")"
done

echo "==> Deploy succeeded: ${SERVICE_NAME} -> ${JAR_NAME}"
