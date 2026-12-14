# Atrastones Backend

Spring Boot **4.1.1** / Java **25** modular monolith with JPA, Liquibase, and PostgreSQL.

See [docs/SERVER_ARCHITECTURE.md](docs/SERVER_ARCHITECTURE.md) for the full multi-project bare-metal Ubuntu VPS architecture.

---

## Local Development

```powershell
# Run locally (dev profile)
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev

# Run tests
.\mvnw.cmd test

# Build fat JAR manually for deployment
.\mvnw.cmd clean package -DskipTests
```

---

## Deployment (Bare-Metal Ubuntu VPS, SSH Key + Scripts)

No Docker, no WSL, and no GitHub Actions required. Deploys run directly from Windows PowerShell over SSH key authentication using reusable server scripts in `/srv/scripts/`.

### 1. SSH Key Setup (One-Time on Local Machine)

A dedicated passwordless deploy key (`~/.ssh/atrastones_deploy_ed25519`) is configured in `~/.ssh/config`:

```sshconfig
Host atrastones-vps
    HostName <VPS_IP>
    User mihan
    IdentityFile ~/.ssh/atrastones_deploy_ed25519
    IdentitiesOnly yes
```

Test connectivity:

```powershell
ssh atrastones-vps "whoami"
```

### 2. Server Scripts (`/srv/scripts/`)

Source copies live in [scripts/server/](scripts/server/) and are installed to `/srv/scripts/` on the VPS:

| Script | Purpose |
|---|---|
| `init-server.sh` | One-time base setup: creates `apps` user, `/srv`, `/etc/apps`, `/var/log/apps`, `/var/backups`, and modular Caddy `import /etc/caddy/sites/*.caddy` |
| `setup-service.sh` | Idempotently provisions any project component (`jar`, `bun`, `node`, or `static`): folders, env file, systemd unit with `MemoryMax`, and Caddy site config |
| `deploy-jar.sh` | Atomic `current.jar` symlink swap, systemd restart, 60s health check, automatic rollback on failure, keeps last 3 releases |
| `deploy-node.sh` | Extracts `.tar.gz` Node/Next.js standalone release, atomic `current` swap, restart, health check + rollback, keeps last 3 |
| `deploy-static.sh` | Extracts `.tar.gz` (or directory) static SPA release, atomic `current` swap, keeps last 3 |

### 3. Provisioning a Project / Component on the VPS

Run once per component via SSH:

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

Then fill in production secrets in `/etc/apps/<project>/<component>.env` (and optional `/etc/apps/<project>/application-prod.yaml` for Spring Boot).

### 4. Deploying the Backend from Windows

1. Build the JAR manually:
   ```powershell
   .\mvnw.cmd clean package -DskipTests
   ```
2. Upload & activate atomically (no build step, uses SSH key):
   ```powershell
   .\scripts\deploy.ps1
   ```

Optional flags:

```powershell
.\scripts\deploy.ps1 -Jar .\target\ecommerce-0.0.1-SNAPSHOT.jar -Project atrastones -Component backend -Port 8081
```

### 5. Useful Server Commands

```bash
# Service status & restart
sudo systemctl status 'atrastones-*'
sudo systemctl restart atrastones-backend

# Live logs (separated per project & component)
tail -f /var/log/apps/atrastones/backend/app.log
tail -f /var/log/apps/atrastones/backend/error.log
tail -f /var/log/apps/atrastones/caddy/api-access.log
sudo journalctl -u atrastones-backend -n 100 --no-pager

# Health check
curl -i http://127.0.0.1:8081/actuator/health

# Manual rollback (re-activate any previous JAR in releases/)
ls -la /srv/atrastones/backend/releases/
sudo /srv/scripts/deploy-jar.sh atrastones backend <previous-jar-filename>

# Validate & reload Caddy after manual edits
sudo caddy validate --config /etc/caddy/Caddyfile && sudo systemctl reload caddy

# Check RAM & disk usage
free -h && df -h /
```
