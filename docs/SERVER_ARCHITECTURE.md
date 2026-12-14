# Multi-Project VPS Server Architecture (Bare-Metal Ubuntu)

Standard directory, user, service, logging, and reverse-proxy layout for hosting multiple projects on a single Ubuntu VPS (4 GB RAM / 2 vCPU) **without Docker**.

---

## 1. Directory Structure

Group everything by **project → component** so adding a new project never collides with existing ones.

```text
/srv/                                   # Application binaries, releases, static builds & uploads
└── <project>/                          # e.g. atrastones/
    ├── backend/                        # Spring Boot JAR
    │   ├── releases/                   # backend-1.0.0-<sha>.jar (keep last 3 for rollback)
    │   ├── current.jar -> releases/... # Atomic symlink swapped on deploy
    │   ├── uploads/                    # Persistent user uploads (never wiped on deploy)
    │   └── deploy.sh                   # Release swap + healthcheck + rollback script
    ├── admin/                          # Static SPA (Vite/React)
    │   ├── releases/
    │   └── current -> releases/<sha>
    └── customer/                       # Next.js standalone (or static)
        ├── releases/
        └── current -> releases/<sha>

/etc/apps/                              # Secrets & production configs (chmod 750, root:apps)
└── <project>/
    ├── backend.env                     # DB credentials, JWT secret, SMS/payment keys
    ├── application-prod.yaml           # Spring Boot prod overrides
    └── customer.env                    # Next.js runtime env vars

/var/log/apps/                          # Separated logs per project & component
└── <project>/
    ├── backend/
    │   ├── app.log                     # Rolling INFO+ application logs
    │   └── error.log                   # Rolling WARN/ERROR logs
    ├── customer/
    │   ├── app.log
    │   └── error.log
    └── caddy/
        ├── api-access.log              # HTTP access logs per virtual host
        ├── admin-access.log
        └── customer-access.log

/var/backups/                           # Automated DB dumps & upload backups
└── <project>/
    └── postgres/
```

---

## 2. Users & Permissions

For a single-owner VPS, two users are enough — simple to manage while still keeping running apps unprivileged:

| User | Role | Shell / Sudo | Permissions |
|---|---|---|---|
| `mihan` | Admin & SSH deploy user | Login shell, `sudo` | SSH access, uploads releases, runs deploy scripts, manages services |
| `apps` | Shared runtime user for all projects | `/usr/sbin/nologin`, **no sudo** | Read-only on `/etc/apps/` & `releases/`; read-write **only** on `uploads/` and `/var/log/apps/` |

Create the shared runtime user once:

```bash
sudo useradd --system --no-create-home --shell /usr/sbin/nologin apps
```

Baseline ownership:

```bash
sudo chown -R root:apps /etc/apps
sudo chmod -R 750 /etc/apps

sudo chown -R apps:apps /var/log/apps
sudo chmod -R 755 /var/log/apps
```

---

## 3. Systemd Services

Name every unit `<project>-<component>.service` under `/etc/systemd/system/`:

```text
/etc/systemd/system/
├── atrastones-backend.service
├── atrastones-customer.service
├── project2-api.service
└── project2-web.service
```

Common operations:

```bash
sudo systemctl status 'atrastones-*'
sudo systemctl restart atrastones-backend
sudo journalctl -u atrastones-backend -n 100 --no-pager
```

### Memory & Resource Guidelines (4 GB RAM / 2 vCPU)

Set `MemoryMax=` in each `.service` file so a single runaway process cannot OOM-kill PostgreSQL or other projects:

| Workload | Recommended Settings |
|---|---|
| Spring Boot (Java 25) | `-Xms256m -Xmx1024m -XX:+ExitOnOutOfMemoryError`, `MemoryMax=1400M` |
| Next.js standalone | `NODE_OPTIONS=--max-old-space-size=256`, `MemoryMax=384M` |
| Static SPA (Admin) | Served directly by Caddy (0 MB Node/Java runtime overhead) |
| PostgreSQL | Tuned via `/etc/postgresql/*/main/conf.d/` (`shared_buffers = 512MB`, `effective_cache_size = 1536MB`) |

Always run services as `User=apps` and `Group=apps` with `Restart=always`, `RestartSec=5`, and `SuccessExitStatus=143` (for Java).

---

## 4. Caddy Reverse Proxy (Split Per Project)

Keep `/etc/caddy/Caddyfile` minimal and import one file per project:

**`/etc/caddy/Caddyfile`**
```caddyfile
{
    # Global options
}

import /etc/caddy/sites/*.caddy
```

**`/etc/caddy/sites/atrastones.caddy`**
```caddyfile
api.atrastones.ir {
    log {
        output file /var/log/apps/atrastones/caddy/api-access.log {
            roll_size 20mb
            roll_keep 5
        }
    }

    encode zstd gzip

    request_body {
        max_size 30MB
    }

    header {
        X-Content-Type-Options nosniff
        X-Frame-Options DENY
        Referrer-Policy strict-origin-when-cross-origin
        -Server
    }

    reverse_proxy 127.0.0.1:8081
}

admin.atrastones.ir {
    log {
        output file /var/log/apps/atrastones/caddy/admin-access.log {
            roll_size 20mb
            roll_keep 5
        }
    }

    root * /srv/atrastones/admin/current
    encode zstd gzip
    try_files {path} /index.html
    file_server
}

atrastones.ir {
    log {
        output file /var/log/apps/atrastones/caddy/customer-access.log {
            roll_size 20mb
            roll_keep 5
        }
    }

    encode zstd gzip
    reverse_proxy 127.0.0.1:3001
}
```

Ensure Caddy can write to `/var/log/apps/<project>/caddy/` (`chown caddy:caddy`). Validate and reload after edits:

```bash
sudo caddy validate --config /etc/caddy/Caddyfile
sudo systemctl reload caddy
```

---

## 5. Port Allocation Convention

Always bind backend and Node services to **`127.0.0.1`** (never `0.0.0.0`) so only Caddy can reach them. Reserve predictable port ranges per project:

| Project | Backend / API | Frontend (Node/Next.js) |
|---|---|---|
| `atrastones` | `127.0.0.1:8081` | `127.0.0.1:3001` |
| `project2` | `127.0.0.1:8082` | `127.0.0.1:3002` |
| `project3` | `127.0.0.1:8083` | `127.0.0.1:3003` |

---

## 6. PostgreSQL Isolation

Run one PostgreSQL instance on the VPS, with **one database and one dedicated role per project**:

| Project | Database | Role |
|---|---|---|
| `atrastones` | `atrastones` | `atrastones_user` |
| `project2` | `project2` | `project2_user` |

Store credentials only in `/etc/apps/<project>/backend.env` (never in git). Schedule nightly `pg_dump` backups into `/var/backups/<project>/postgres/` with a 7–14 day retention policy.

---

## 7. Releases & Rollback Flow

Every deployable component uses a `releases/` folder + atomic `current` symlink:

1. Upload the new build artifact into `releases/<version-or-sha>`.
2. Update the symlink atomically (`ln -sfn releases/<new> current.jar` or `current`).
3. Restart the systemd service (for JAR / Node apps) — static SPAs need no restart.
4. Run a health check (e.g. `curl -fsS http://127.0.0.1:8081/actuator/health`).
5. On failure, point `current` back to the previous release and restart.
6. Prune old releases, keeping the last 3.

---

## 8. Logging Strategy

- **App logs (`app.log` / `error.log`):** Written by the app (e.g. `logback-spring.xml` under `prod` profile) to `/var/log/apps/<project>/<component>/` with size + time rotation caps so disk usage stays bounded.
- **HTTP access logs (`*-access.log`):** Written by Caddy to `/var/log/apps/<project>/caddy/` with `roll_size 20mb` and `roll_keep 5`.
- **Startup / crash logs:** Captured automatically by `journalctl -u <project>-<component>` if the JVM or Node process crashes before opening its log file.
