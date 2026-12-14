#!/usr/bin/env bash
set -euo pipefail

# One-time idempotent base setup for a multi-project bare-metal Ubuntu VPS.
# Usage: sudo /srv/scripts/init-server.sh [deploy_user]

if [[ $EUID -ne 0 ]]; then
    echo "ERROR: Run this script with sudo." >&2
    exit 1
fi

DEPLOY_USER="${1:-${SUDO_USER:-mihan}}"
APP_USER="apps"

echo "==> 1. Ensuring runtime system user '${APP_USER}' exists..."
if ! id -u "${APP_USER}" >/dev/null 2>&1; then
    useradd --system --no-create-home --shell /usr/sbin/nologin "${APP_USER}"
    echo "    Created system user '${APP_USER}'."
else
    echo "    User '${APP_USER}' already exists."
fi

if id -u "${DEPLOY_USER}" >/dev/null 2>&1; then
    usermod -aG "${APP_USER}" "${DEPLOY_USER}"
fi

echo "==> 2. Creating base directories..."
install -d -m 755 -o root -g root /srv /srv/scripts /var/backups
install -d -m 750 -o root -g "${APP_USER}" /etc/apps
install -d -m 755 -o "${APP_USER}" -g "${APP_USER}" /var/log/apps
install -d -m 755 -o root -g root /etc/caddy/sites

echo "==> 3. Configuring Caddy to import /etc/caddy/sites/*.caddy..."
CADDYFILE="/etc/caddy/Caddyfile"
if [[ -f "${CADDYFILE}" ]] && ! grep -q 'import /etc/caddy/sites/\*\.caddy' "${CADDYFILE}"; then
    BACKUP="${CADDYFILE}.bak.$(date +%Y%m%d%H%M%S)"
    cp -a "${CADDYFILE}" "${BACKUP}"
    echo "    Backed up existing Caddyfile to ${BACKUP}"

    cat > "${CADDYFILE}" <<'EOF'
{
    # Global Caddy options
}

import /etc/caddy/sites/*.caddy
EOF
    echo "    Updated ${CADDYFILE} to import /etc/caddy/sites/*.caddy"
elif [[ ! -f "${CADDYFILE}" ]]; then
    cat > "${CADDYFILE}" <<'EOF'
{
    # Global Caddy options
}

import /etc/caddy/sites/*.caddy
EOF
fi

if command -v caddy >/dev/null 2>&1; then
    runuser -u caddy -- caddy validate --config "${CADDYFILE}" >/dev/null
    if systemctl is-active --quiet caddy; then
        systemctl reload caddy
    fi
    echo "    Caddy config validated."
fi

echo "==> Base server initialization complete."
