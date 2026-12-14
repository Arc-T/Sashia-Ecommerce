#!/usr/bin/env bash
set -euo pipefail

# Idempotently provision a project component (directories, systemd unit, Caddy site).
#
# Examples:
#   sudo /srv/scripts/setup-service.sh --project atrastones --component backend  --type jar    --domain api.atrastones.ir   --port 8081
#   sudo /srv/scripts/setup-service.sh --project atrastones --component admin    --type static --domain admin.atrastones.ir
#   sudo /srv/scripts/setup-service.sh --project atrastones --component customer --type bun    --domain atrastones.ir       --port 3001

if [[ $EUID -ne 0 ]]; then
    echo "ERROR: Run this script with sudo." >&2
    exit 1
fi

PROJECT=""
COMPONENT=""
TYPE=""
DOMAIN=""
PORT=""
XMX="1024m"
MEM_MAX=""
MAX_BODY="30MB"
DEPLOY_USER="${SUDO_USER:-mihan}"
APP_USER="apps"

usage() {
    cat <<EOF
Usage: sudo $0 --project <name> --component <name> --type <jar|bun|node|static> --domain <host> [options]

Required:
  --project <name>      Project name (e.g. atrastones)
  --component <name>    Component name (e.g. backend, admin, customer)
  --type <type>         One of: jar, bun, node, static
  --domain <host>       Domain or site address for Caddy (e.g. api.atrastones.ir)

Options:
  --port <port>         Localhost port (required for jar, bun, and node)
  --xmx <size>          JVM max heap for jar type (default: 1024m)
  --mem-max <size>      systemd MemoryMax (default: 1400M for jar, 384M for bun/node)
  --max-body <size>     Caddy max request body (default: 30MB)
  --deploy-user <user>  User that uploads releases via scp (default: \$SUDO_USER or mihan)
EOF
    exit 1
}

while [[ $# -gt 0 ]]; do
    case "$1" in
        --project)     PROJECT="$2"; shift 2 ;;
        --component)   COMPONENT="$2"; shift 2 ;;
        --type)        TYPE="$2"; shift 2 ;;
        --domain)      DOMAIN="$2"; shift 2 ;;
        --port)        PORT="$2"; shift 2 ;;
        --xmx)         XMX="$2"; shift 2 ;;
        --mem-max)     MEM_MAX="$2"; shift 2 ;;
        --max-body)    MAX_BODY="$2"; shift 2 ;;
        --deploy-user) DEPLOY_USER="$2"; shift 2 ;;
        -h|--help)     usage ;;
        *)             echo "Unknown option: $1" >&2; usage ;;
    esac
done

[[ -n "${PROJECT}" && -n "${COMPONENT}" && -n "${TYPE}" && -n "${DOMAIN}" ]] || usage

if [[ "${TYPE}" != "jar" && "${TYPE}" != "bun" && "${TYPE}" != "node" && "${TYPE}" != "static" ]]; then
    echo "ERROR: --type must be jar, bun, node, or static." >&2
    exit 1
fi

if [[ "${TYPE}" != "static" && -z "${PORT}" ]]; then
    echo "ERROR: --port is required for type '${TYPE}'." >&2
    exit 1
fi

if [[ -z "${MEM_MAX}" ]]; then
    if [[ "${TYPE}" == "jar" ]]; then MEM_MAX="1400M"; else MEM_MAX="384M"; fi
fi

SRV_DIR="/srv/${PROJECT}/${COMPONENT}"
ETC_DIR="/etc/apps/${PROJECT}"
LOG_DIR="/var/log/apps/${PROJECT}/${COMPONENT}"
CADDY_LOG_DIR="/var/log/apps/${PROJECT}/caddy"
BACKUP_DIR="/var/backups/${PROJECT}/postgres"
SERVICE_NAME="${PROJECT}-${COMPONENT}"

echo "==> 1. Creating directories for ${SERVICE_NAME} (${TYPE})..."
install -d -m 755 -o root -g root "/srv/${PROJECT}" "${SRV_DIR}" "${BACKUP_DIR}"
install -d -m 775 -o "${DEPLOY_USER}" -g "${APP_USER}" "${SRV_DIR}/releases"
install -d -m 750 -o root -g "${APP_USER}" "${ETC_DIR}"
install -d -m 755 -o "${APP_USER}" -g "${APP_USER}" "/var/log/apps/${PROJECT}" "${LOG_DIR}"
install -d -m 755 -o caddy -g caddy "${CADDY_LOG_DIR}"

if [[ "${TYPE}" == "jar" ]]; then
    install -d -m 755 -o "${APP_USER}" -g "${APP_USER}" "${SRV_DIR}/uploads"
fi

if [[ "${TYPE}" != "static" ]]; then
    ENV_FILE="${ETC_DIR}/${COMPONENT}.env"
    if [[ ! -f "${ENV_FILE}" ]]; then
        cat > "${ENV_FILE}" <<EOF
# Environment variables for ${SERVICE_NAME}
# Fill in production secrets and keep chmod 640 (root:${APP_USER}).
EOF
        chown root:"${APP_USER}" "${ENV_FILE}"
        chmod 640 "${ENV_FILE}"
        echo "    Created env template: ${ENV_FILE}"
    fi
fi

echo "==> 2. Configuring systemd unit..."
UNIT_FILE="/etc/systemd/system/${SERVICE_NAME}.service"
if [[ "${TYPE}" == "jar" ]]; then
    cat > "${UNIT_FILE}" <<EOF
[Unit]
Description=${PROJECT} ${COMPONENT} (Spring Boot)
After=network-online.target postgresql.service
Wants=network-online.target

[Service]
Type=simple
User=${APP_USER}
Group=${APP_USER}
WorkingDirectory=${SRV_DIR}
EnvironmentFile=${ETC_DIR}/${COMPONENT}.env
ExecStart=/usr/bin/java \\
  -Xms256m -Xmx${XMX} \\
  -XX:MaxMetaspaceSize=256m \\
  -XX:+ExitOnOutOfMemoryError \\
  -jar ${SRV_DIR}/current.jar \\
  --spring.profiles.active=prod \\
  --spring.config.additional-location=optional:file:${ETC_DIR}/ \\
  --server.address=127.0.0.1 \\
  --server.port=${PORT} \\
  --logging.file.path=${LOG_DIR}
SuccessExitStatus=143
TimeoutStopSec=30
Restart=always
RestartSec=5
MemoryMax=${MEM_MAX}
LimitNOFILE=65536
NoNewPrivileges=true
PrivateTmp=true

[Install]
WantedBy=multi-user.target
EOF
    systemctl daemon-reload
    systemctl enable "${SERVICE_NAME}.service" >/dev/null
    echo "    Installed and enabled ${UNIT_FILE}"

elif [[ "${TYPE}" == "bun" ]]; then
    BUN_BIN="$(command -v bun || echo /usr/local/bin/bun)"
    cat > "${UNIT_FILE}" <<EOF
[Unit]
Description=${PROJECT} ${COMPONENT} (Bun)
After=network-online.target
Wants=network-online.target

[Service]
Type=simple
User=${APP_USER}
Group=${APP_USER}
WorkingDirectory=${SRV_DIR}/current
Environment=NODE_ENV=production
Environment=HOSTNAME=127.0.0.1
Environment=PORT=${PORT}
EnvironmentFile=${ETC_DIR}/${COMPONENT}.env
ExecStart=${BUN_BIN} ${SRV_DIR}/current/server.js
StandardOutput=append:${LOG_DIR}/app.log
StandardError=append:${LOG_DIR}/error.log
TimeoutStopSec=20
Restart=always
RestartSec=5
MemoryMax=${MEM_MAX}
NoNewPrivileges=true
PrivateTmp=true

[Install]
WantedBy=multi-user.target
EOF
    systemctl daemon-reload
    systemctl enable "${SERVICE_NAME}.service" >/dev/null
    echo "    Installed and enabled ${UNIT_FILE}"

elif [[ "${TYPE}" == "node" ]]; then
    NODE_BIN="$(command -v node || echo /usr/bin/node)"
    cat > "${UNIT_FILE}" <<EOF
[Unit]
Description=${PROJECT} ${COMPONENT} (Node.js)
After=network-online.target
Wants=network-online.target

[Service]
Type=simple
User=${APP_USER}
Group=${APP_USER}
WorkingDirectory=${SRV_DIR}/current
Environment=NODE_ENV=production
Environment=HOSTNAME=127.0.0.1
Environment=PORT=${PORT}
Environment=NODE_OPTIONS=--max-old-space-size=256
EnvironmentFile=${ETC_DIR}/${COMPONENT}.env
ExecStart=${NODE_BIN} ${SRV_DIR}/current/server.js
StandardOutput=append:${LOG_DIR}/app.log
StandardError=append:${LOG_DIR}/error.log
TimeoutStopSec=20
Restart=always
RestartSec=5
MemoryMax=${MEM_MAX}
NoNewPrivileges=true
PrivateTmp=true

[Install]
WantedBy=multi-user.target
EOF
    systemctl daemon-reload
    systemctl enable "${SERVICE_NAME}.service" >/dev/null
    echo "    Installed and enabled ${UNIT_FILE}"
else
    echo "    Static component — no systemd service needed."
fi

echo "==> 3. Writing Caddy site config..."
CADDY_SITE="/etc/caddy/sites/${SERVICE_NAME}.caddy"
if [[ "${TYPE}" == "static" ]]; then
    cat > "${CADDY_SITE}" <<EOF
${DOMAIN} {
    log {
        output file ${CADDY_LOG_DIR}/${COMPONENT}-access.log {
            roll_size 20mb
            roll_keep 5
        }
    }

    encode zstd gzip

    header {
        X-Content-Type-Options nosniff
        X-Frame-Options DENY
        Referrer-Policy strict-origin-when-cross-origin
        -Server
    }

    root * ${SRV_DIR}/current
    try_files {path} /index.html
    file_server
}
EOF
else
    cat > "${CADDY_SITE}" <<EOF
${DOMAIN} {
    log {
        output file ${CADDY_LOG_DIR}/${COMPONENT}-access.log {
            roll_size 20mb
            roll_keep 5
        }
    }

    encode zstd gzip

    request_body {
        max_size ${MAX_BODY}
    }

    header {
        X-Content-Type-Options nosniff
        X-Frame-Options DENY
        Referrer-Policy strict-origin-when-cross-origin
        -Server
    }

    reverse_proxy 127.0.0.1:${PORT}
}
EOF
fi

runuser -u caddy -- caddy validate --config /etc/caddy/Caddyfile >/dev/null
if systemctl is-active --quiet caddy; then
    systemctl reload caddy
fi
echo "    Installed ${CADDY_SITE} and reloaded Caddy."

echo "==> Done! Ready to deploy releases to ${SRV_DIR}/releases/"
