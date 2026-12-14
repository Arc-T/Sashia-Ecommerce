#!/usr/bin/env bash
set -euo pipefail

# Atomic static SPA deployment (e.g. Vite/React Admin) with release pruning.
# Usage: sudo /srv/scripts/deploy-static.sh <project> <component> <archive.tar.gz|dir-name>

if [[ $EUID -ne 0 ]]; then
    echo "ERROR: Run this script with sudo." >&2
    exit 1
fi

if [[ $# -lt 3 ]]; then
    echo "Usage: sudo $0 <project> <component> <archive.tar.gz|dir-name>" >&2
    exit 1
fi

PROJECT="$1"
COMPONENT="$2"
ARTIFACT="$(basename "$3")"
KEEP_RELEASES="${KEEP_RELEASES:-3}"

SRV_DIR="/srv/${PROJECT}/${COMPONENT}"
RELEASES_DIR="${SRV_DIR}/releases"
SOURCE_PATH="${RELEASES_DIR}/${ARTIFACT}"
CURRENT_LINK="${SRV_DIR}/current"

if [[ ! -e "${SOURCE_PATH}" ]]; then
    echo "ERROR: Artifact not found: ${SOURCE_PATH}" >&2
    exit 1
fi

if [[ -f "${SOURCE_PATH}" && "${ARTIFACT}" == *.tar.gz ]]; then
    RELEASE_NAME="${ARTIFACT%.tar.gz}"
    RELEASE_DIR="${RELEASES_DIR}/${RELEASE_NAME}"
    rm -rf "${RELEASE_DIR}"
    mkdir -p "${RELEASE_DIR}"
    tar -xzf "${SOURCE_PATH}" -C "${RELEASE_DIR}"
    rm -f "${SOURCE_PATH}"
elif [[ -d "${SOURCE_PATH}" ]]; then
    RELEASE_DIR="${SOURCE_PATH}"
else
    echo "ERROR: Artifact must be a .tar.gz archive or a directory inside ${RELEASES_DIR}." >&2
    exit 1
fi

chmod -R a+rX "${RELEASE_DIR}"

echo "==> Switching ${CURRENT_LINK} -> ${RELEASE_DIR}"
ln -sfn "${RELEASE_DIR}" "${CURRENT_LINK}"

echo "==> Pruning old releases (keeping last ${KEEP_RELEASES})..."
ACTIVE_TARGET="$(readlink -f "${CURRENT_LINK}")"
mapfile -t OLD_DIRS < <(ls -1dt "${RELEASES_DIR}"/*/ 2>/dev/null | tail -n +"$((KEEP_RELEASES + 1))" || true)
for dir in "${OLD_DIRS[@]}"; do
    dir="${dir%/}"
    [[ "$(readlink -f "${dir}")" == "${ACTIVE_TARGET}" ]] && continue
    rm -rf "${dir}"
    echo "    Removed old release: $(basename "${dir}")"
done

echo "==> Static deploy succeeded: ${PROJECT}-${COMPONENT} -> $(basename "${RELEASE_DIR}")"
