#!/usr/bin/env bash
set -euo pipefail

# Atomic Node.js / Next.js standalone deployment with health check, auto-rollback, and pruning.
# Usage: sudo /srv/scripts/deploy-node.sh <project> <component> <archive.tar.gz> [port] [health-path]

if [[ $EUID -ne 0 ]]; then
    echo "ERROR: Run this script with sudo." >&2
    exit 1
fi

if [[ $# -lt 3 ]]; then
    echo "Usage: sudo $0 <project> <component> <archive.tar.gz> [port] [health-path]" >&2
    exit 1
fi

PROJECT="$1"
COMPONENT="$2"
ARCHIVE="$(basename "$3")"
PORT="${4:-}"
HEALTH_PATH="${5:-/}"
KEEP_RELEASES="${KEEP_RELEASES:-3}"

SRV_DIR="/srv/${PROJECT}/${COMPONENT}"
RELEASES_DIR="${SRV_DIR}/releases"
ARCHIVE_PATH="${RELEASES_DIR}/${ARCHIVE}"
CURRENT_LINK="${SRV_DIR}/current"
SERVICE_NAME="${PROJECT}-${COMPONENT}.service"

if [[ ! -f "${ARCHIVE_PATH}" ]]; then
    echo "ERROR: Archive not found: ${ARCHIVE_PATH}" >&2
    exit 1
fi

if [[ -z "${PORT}" ]]; then
    PORT="$(grep -oP '(?<=Environment=PORT=)\d+' "/etc/systemd/system/${SERVICE_NAME}" 2>/dev/null || true)"
fi

PREVIOUS_DIR=""
if [[ -L "${CURRENT_LINK}" ]]; then
    PREVIOUS_DIR="$(readlink -f "${CURRENT_LINK}" || true)"
fi

RELEASE_DIR="${RELEASES_DIR}/${ARCHIVE%.tar.gz}"
rm -rf "${RELEASE_DIR}"
mkdir -p "${RELEASE_DIR}"
tar -xzf "${ARCHIVE_PATH}" -C "${RELEASE_DIR}"
rm -f "${ARCHIVE_PATH}"

# Hoist pnpm transitive packages when standalone bundle was archived from Windows
if [[ -d "${RELEASE_DIR}/node_modules/.pnpm" ]]; then
    for pkg_dir in "${RELEASE_DIR}"/node_modules/.pnpm/*/node_modules/*; do
        [[ -e "${pkg_dir}" ]] || continue
        name="$(basename "${pkg_dir}")"
        if [[ "${name}" == @* ]]; then
            mkdir -p "${RELEASE_DIR}/node_modules/${name}"
            for scoped in "${pkg_dir}"/*; do
                [[ -e "${scoped}" ]] || continue
                sname="$(basename "${scoped}")"
                [[ -e "${RELEASE_DIR}/node_modules/${name}/${sname}" ]] || ln -s "${scoped}" "${RELEASE_DIR}/node_modules/${name}/${sname}"
            done
        else
            [[ -e "${RELEASE_DIR}/node_modules/${name}" ]] || ln -s "${pkg_dir}" "${RELEASE_DIR}/node_modules/${name}"
        fi
    done
fi

chown -R root:apps "${RELEASE_DIR}"
chmod -R a+rX "${RELEASE_DIR}"

echo "==> Switching ${CURRENT_LINK} -> ${RELEASE_DIR}"
ln -sfn "${RELEASE_DIR}" "${CURRENT_LINK}"

echo "==> Restarting ${SERVICE_NAME}..."
systemctl restart "${SERVICE_NAME}"

HEALTH_OK=false
if [[ -n "${PORT}" ]]; then
    HEALTH_URL="http://127.0.0.1:${PORT}${HEALTH_PATH}"
    echo "==> Waiting for health check at ${HEALTH_URL} (up to 30s)..."
    for _ in $(seq 1 15); do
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

    if [[ -n "${PREVIOUS_DIR}" && -d "${PREVIOUS_DIR}" && "${PREVIOUS_DIR}" != "${RELEASE_DIR}" ]]; then
        echo "==> Rolling back to ${PREVIOUS_DIR}..." >&2
        ln -sfn "${PREVIOUS_DIR}" "${CURRENT_LINK}"
        systemctl restart "${SERVICE_NAME}" || true
    fi
    exit 1
fi

echo "==> Health check passed! Pruning old releases (keeping last ${KEEP_RELEASES})..."
ACTIVE_TARGET="$(readlink -f "${CURRENT_LINK}")"
mapfile -t OLD_DIRS < <(ls -1dt "${RELEASES_DIR}"/*/ 2>/dev/null | tail -n +"$((KEEP_RELEASES + 1))" || true)
for dir in "${OLD_DIRS[@]}"; do
    dir="${dir%/}"
    [[ "$(readlink -f "${dir}")" == "${ACTIVE_TARGET}" ]] && continue
    rm -rf "${dir}"
    echo "    Removed old release: $(basename "${dir}")"
done

echo "==> Node deploy succeeded: ${SERVICE_NAME} -> $(basename "${RELEASE_DIR}")"
