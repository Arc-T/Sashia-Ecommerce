## Deployment

### Automatic Deploy (GitHub Actions)

Pushing to `main` triggers [ci-cd.yml](.github/workflows/ci-cd.yml):
1. Runs `./mvnw -B test -Dspring.jpa.hibernate.ddl-auto=validate` on GitHub's Ubuntu runner (Java 25, H2).
2. Builds the fat JAR as `backend-<version>-<git-sha>.jar`, uploads it and `deploy/deploy.sh` to `/opt/sashia/`, and runs `deploy.sh` (pre-deploy DB backup → atomic symlink swap → restart → health check → auto-rollback on failure).

Required GitHub repository secrets (**Settings → Secrets and variables → Actions**):
- `VPS_HOST` — server IP
- `VPS_USER` — SSH login user (e.g. `root`)
- `VPS_SSH_KEY` — private SSH key whose public key is in `~/.ssh/authorized_keys` on the server
- `VPS_PORT` *(optional, defaults to `22`)*

### Server Commands (Ubuntu)

```bash
# Live logs
journalctl -u sashia -f
tail -f /var/log/atrastones/app.log

# Service status & restart
systemctl status sashia
systemctl restart sashia

# Health check
curl -i http://127.0.0.1:8080/actuator/health

# Manual release activation (if JAR is already in /opt/sashia/releases/)
/opt/sashia/deploy.sh <jar-filename>

# Manual DB backup
/usr/local/bin/sashia-db-backup.sh

# Reload Caddy after editing /etc/caddy/Caddyfile
caddy validate --config /etc/caddy/Caddyfile && systemctl reload caddy

# Check RAM usage
free -h
```

### Server Setup Summary (Ubuntu — 4 GB RAM, 2 Cores, No Docker)

- **Stack:** Caddy (reverse proxy + auto-HTTPS on `80`/`443`) → `systemd` (`sashia.service`, Temurin 25 JRE on `127.0.0.1:8080`) → PostgreSQL (`127.0.0.1:5432`)
- **System & Memory:**
  - 2 GB swapfile (`/swapfile`) as OOM safety net
  - Non-root service user: `sashia` (`--shell /usr/sbin/nologin`)
  - JVM limits: `-Xms512m -Xmx1536m -XX:MaxMetaspaceSize=256m -XX:+ExitOnOutOfMemoryError`
  - PostgreSQL tuning (`/etc/postgresql/<ver>/main/conf.d/99-sashia-tuning.conf`): `shared_buffers = 512MB`, `effective_cache_size = 1536MB`, `work_mem = 8MB`, `max_connections = 50`, `listen_addresses = 'localhost'`
- **Key Paths on Server:**
  - `/opt/sashia/releases/` — versioned fat JARs (last 5 kept)
  - `/opt/sashia/current.jar` — symlink to active release
  - `/opt/sashia/deploy.sh` — pre-deploy backup, atomic swap, restart, 60s health check + auto-rollback
  - `/opt/sashia/backups/` — pre-deploy `pg_dump` backups (last 14 kept)
  - `/etc/sashia/application-prod.yaml` — external Spring prod config
  - `/etc/sashia/sashia.env` — production secrets & environment variables (`chmod 640`, `root:sashia`)
  - `/etc/systemd/system/sashia.service` — `systemd` unit
  - `/etc/caddy/Caddyfile` — Caddy reverse proxy (30 MB max upload body, gzip/zstd)
  - `/var/lib/sashia/uploads/` — persistent media uploads (`MEDIA_ROOT`)
  - `/var/log/atrastones/` — Logback `app.log` & `error.log`
  - `/var/backups/sashia/` — daily 03:30 AM `pg_dump` backups via `/etc/cron.d/sashia-db-backup` (last 14 days kept)
- **Networking & Security:**
  - UFW allows only `22`, `80`, `443`
  - Spring Boot (`8080`) and PostgreSQL (`5432`) are bound to `127.0.0.1` only
  - Remote DB access (Navicat) uses an **SSH Tunnel** over port `22` to `127.0.0.1:5432` as `sashia` (`SUPERUSER`)

---
