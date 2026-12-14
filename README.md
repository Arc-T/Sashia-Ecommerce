# Atrastones Backend

Spring Boot **4.1.1** / Java **25** modular monolith with JPA, Liquibase, and PostgreSQL.

See [docs/SERVER_ARCHITECTURE.md](docs/SERVER_ARCHITECTURE.md) for the full multi-project bare-metal Ubuntu VPS architecture.

---

## Local Development

```powershell
# Run locally (dev profile, port 8080)
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev

# Run tests
.\mvnw.cmd test

# Build fat JAR manually for deployment
.\mvnw.cmd clean package -DskipTests
```

---

## Production Architecture & Server Paths

| Item | Value / Path |
|---|---|
| **Domain** | `https://api.atrastones.ir` |
| **Runtime** | Temurin JRE 25 (`/usr/bin/java`), `-Xms256m -Xmx1024m`, `MemoryMax=1400M` |
| **Bind Address** | `127.0.0.1:8081` (loopback only, fronted by Caddy) |
| **Systemd Service** | `/etc/systemd/system/atrastones-backend.service` (`User=apps`, `Group=apps`) |
| **Active Release Symlink** | `/srv/atrastones/backend/current.jar` |
| **Releases Directory** | `/srv/atrastones/backend/releases/` *(last 3 kept)* |
| **Persistent Uploads (`MEDIA_ROOT`)** | `/srv/atrastones/backend/uploads/` |
| **Prod Config & Secrets** | `/etc/apps/atrastones/application-prod.yaml`, `/etc/apps/atrastones/backend.env` (`chmod 640 root:apps`) |
| **Application Logs (Logback)** | `/var/log/apps/atrastones/backend/app.log` (INFO+, 300 MB cap) & `error.log` (ERROR, 200 MB cap) |
| **Caddy Config & Access Log** | `/etc/caddy/sites/atrastones-backend.caddy` → `/var/log/apps/atrastones/caddy/backend-access.log` |
| **PostgreSQL** | Local `127.0.0.1:5432`, database `atrastones`, owner `mihan` |
| **DB Backups Directory** | `/var/backups/atrastones/postgres/` |
| **Shared VPS Scripts** | `/srv/scripts/` (`init-server.sh`, `setup-service.sh`, `deploy-jar.sh`, `deploy-node.sh`, `deploy-static.sh`) |

---

## Deployment (Windows PowerShell + SSH Key)

No Docker, no WSL, and no GitHub Actions required. Deploys run from Windows PowerShell over a dedicated passwordless SSH key (`~/.ssh/atrastones_deploy_ed25519`) configured in `~/.ssh/config` as `atrastones-vps`:

```sshconfig
Host atrastones-vps
    HostName <VPS_IP>
    User mihan
    IdentityFile ~/.ssh/atrastones_deploy_ed25519
    IdentitiesOnly yes
```

### Every Deploy (2 commands from `Backend/`)

```powershell
# 1. Build fat JAR locally
.\mvnw.cmd clean package -DskipTests

# 2. Upload + atomic symlink swap + restart + 60s health check (auto-rolls back on failure)
.\scripts\deploy.ps1
```

Optional flags:

```powershell
.\scripts\deploy.ps1 -Jar .\target\ecommerce-1.0.0.jar -Project atrastones -Component backend -Port 8081
```

### One-Time Provisioning (For Any New Project/Component)

Source copies of all server scripts live in [scripts/server/](scripts/server/) and are installed at `/srv/scripts/`:

```bash
# Backend (Spring Boot JAR)
sudo /srv/scripts/setup-service.sh \
  --project atrastones --component backend --type jar \
  --domain api.atrastones.ir --port 8081 --xmx 1024m --mem-max 1400M

# Admin (Static SPA)
sudo /srv/scripts/setup-service.sh \
  --project atrastones --component admin --type static \
  --domain admin.atrastones.ir

# Customer (Next.js standalone on Bun)
sudo /srv/scripts/setup-service.sh \
  --project atrastones --component customer --type bun \
  --domain atrastones.ir --port 3001 --mem-max 384M
```

---

## Production Operations & Troubleshooting

All commands below can be run directly from your local Windows PowerShell via `ssh atrastones-vps "..."`:

```powershell
# Service status & restart
ssh atrastones-vps "sudo systemctl status atrastones-backend --no-pager"
ssh atrastones-vps "sudo systemctl restart atrastones-backend"

# Health check
ssh atrastones-vps "curl -i http://127.0.0.1:8081/actuator/health"

# Live logs (separated app, error, and HTTP access logs)
ssh atrastones-vps "tail -f /var/log/apps/atrastones/backend/app.log"
ssh atrastones-vps "tail -f /var/log/apps/atrastones/backend/error.log"
ssh atrastones-vps "tail -f /var/log/apps/atrastones/caddy/backend-access.log"
ssh atrastones-vps "sudo journalctl -u atrastones-backend -n 100 --no-pager"

# Edit production secrets & reload
ssh -t atrastones-vps "sudo nano /etc/apps/atrastones/backend.env"
ssh atrastones-vps "sudo systemctl restart atrastones-backend"

# Manual rollback to a previous release
ssh atrastones-vps "ls -lt /srv/atrastones/backend/releases/"
ssh atrastones-vps "sudo /srv/scripts/deploy-jar.sh atrastones backend <previous-jar-filename>"

# Validate & reload Caddy after manual edits
ssh atrastones-vps "sudo runuser -u caddy -- caddy validate --config /etc/caddy/Caddyfile && sudo systemctl reload caddy"

# Preview locally via SSH tunnel (http://localhost:8081/actuator/health)
ssh -N -L 8081:127.0.0.1:8081 atrastones-vps

# Check RAM & disk usage
ssh atrastones-vps "free -h && df -h /"
```
