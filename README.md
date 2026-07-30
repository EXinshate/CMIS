# CMIS - Construction Material Quality Management System

A full-stack demo system for managing the **on-site acceptance, sampling, inspection, report linking, recheck, and traceability** of construction materials in building projects.

> Original Chinese name: 建筑工程材料进场验收登记与检测报告关联系统
> Tagline: End-to-end lifecycle of construction material quality data.

---

## 1. Features

The system covers the **9-stage quality-control workflow** of construction materials:

| Stage | Module | Description |
|------:|--------|-------------|
| F1 | **Basic Data** | Projects, materials, suppliers, testing labs |
| F2 | **Acceptance** | Inbound material acceptance orders and audit |
| F3 | **Sampling** | Sampling task creation, sealing, sending to lab |
| F4 | **Inspection** | Inspection report registration and conclusion |
| F5 | **Report Link** | Auto / manual linkage between acceptance order and inspection report |
| F6 | **Recheck** | Recheck task generation when a report fails |
| F7 | **Traceability** | Full-chain traceability query (project -> material -> supplier -> lab) |
| F8 | **Statistics** | Dashboards: pass rate, sample count, lab workload, recheck rate |
| F9 | **System** | Users, roles, menus, dictionaries |

Cross-cutting features:

- JWT-based authentication (Spring Security + JJWT 0.12.5)
- Role-based authorization (RBAC) with `sys_role` / `sys_menu` / `sys_user_role` / `sys_role_menu`
- Unified `Result<T>` API response envelope and `GlobalExceptionHandler`
- JPA soft-delete (`@SQLDelete` + `deleted` column) on every business entity
- Vue 3 + Vite + Element Plus SPA on the front end, with `axios` proxying `/api` to the backend
- ECharts dashboards for F8 statistics

---

## 2. Tech Stack

| Layer    | Technology |
|----------|------------|
| Backend  | Spring Boot 3.2.5, Spring Web, Spring Data JPA, Spring Security, Hibernate 6 |
| Language | Java 17 |
| Database | MySQL 8.0 (schema `cmis`) |
| Auth     | JJWT 0.12.5 (HS256), BCrypt password hashing |
| Build    | Maven 3.9 (multi-module: `cmis-app`, `cmis-common`, `cmis-security`, `cmis-modules/F1`...`F9`) |
| Frontend | Vue 3.4, Vue Router 4, Pinia 2, Element Plus 2.6, ECharts 5, Axios 1.6, Vite 5 |
| Runtime  | Node.js 18+, Docker (optional, for MySQL container) |

---

## 3. Repository Layout

```
.
├── backend/                     Spring Boot multi-module Maven project
│   ├── pom.xml                  Parent POM (declares all 12 sub-modules)
│   ├── cmis-common/             Shared DTOs, Result, exceptions, BaseEntity
│   ├── cmis-security/           Spring Security config, JWT filter, user details
│   ├── cmis-app/                Executable Spring Boot application
│   └── cmis-modules/
│       ├── F1-basicdata/        project / material / supplier / lab CRUD
│       ├── F2-acceptance/       acceptance order + items + audit
│       ├── F3-sampling/         sampling task
│       ├── F4-report/           inspection report
│       ├── F5-link/             acceptance <-> report link
│       ├── F6-recheck/          recheck task
│       ├── F7-trace/            traceability query
│       ├── F8-statistics/       dashboards
│       └── F9-system/           user / role / menu / dict
├── frontend/                    Vue 3 + Vite SPA
│   ├── src/
│   │   ├── api/                 axios request wrappers per module
│   │   ├── views/               Page components grouped by F1 - F9
│   │   ├── layouts/             DefaultLayout, BlankLayout
│   │   ├── router/              vue-router config (one route per F-module)
│   │   └── store/               pinia stores (user, app)
│   ├── vite.config.js           Dev server + proxy
│   └── package.json
├── docker/
│   ├── mysql/                   MySQL data + my.cnf
│   ├── minio/                   (optional) object storage
│   ├── redis/                   (optional) cache
│   ├── nginx/                   (optional) reverse proxy
│   └── sql/01-test-data.sql     Seed data for 4 projects, 5 suppliers, 4 labs, 10 materials, 9 acceptance orders, ...
├── start.bat / start.ps1        One-click launcher (Windows)
├── stop.bat  / stop.ps1         One-click stopper
├── seed-data.bat                Reset DB and re-seed test data
├── fix-bom.ps1                  Add UTF-8 BOM to .ps1 scripts if needed
└── logs/                        Runtime logs (created at startup)
```

---

## 4. Prerequisites

| Tool    | Version  | Verify |
|---------|----------|--------|
| JDK     | 17+      | `java -version` |
| Maven   | 3.8+     | `mvn -v` |
| Node.js | 18+      | `node -v` |
| Docker  | 20+ (optional, for MySQL container) | `docker -v` |
| MySQL   | 8.0 (if not using Docker) | `mysql --version` |

> MySQL is the only **required** external service. You can either run it as a Docker container
> (the `start.ps1` script will start `cmis-mysql` automatically) or use a local MySQL instance
> and set the connection in `backend/cmis-app/src/main/resources/application.yml`.

---

## 5. Quick Start (Windows)

### 5.1 One-click start

Double-click `start.bat`, or from a PowerShell window:

```powershell
.\start.ps1
```

The launcher will:

1. Check Java, Maven, Node, Docker.
2. Start the `cmis-mysql` container (if Docker is present), wait 15 s for init.
3. Free port 8080 if occupied, then launch the backend in a hidden window.
4. Wait for `POST /api/auth/login` to respond (any HTTP code means Tomcat is up).
5. `npm install` on first run, then launch the Vite dev server on port 3000.
6. Open `http://127.0.0.1:3000` in your default browser.

### 5.2 One-click stop

```powershell
.\stop.ps1
```

Stops the frontend (3000), backend (8080), and any orphan `vite` processes. It will also ask
whether to stop the MySQL container.

### 5.3 Reset & reseed test data

```powershell
.\seed-data.bat
```

Truncates all business tables (`bd_*`, `act_*`, `smp_*`, `rpt_*`, `lnk_*`, `rck_*`) and
re-inserts demo data from `docker/sql/01-test-data.sql`. The backend will auto-create the
`admin / admin123` account on first start if `sys_user` is empty.

### 5.4 Manual start (cross-platform)

**Backend**

```bash
cd backend
mvn clean package -DskipTests
java -jar cmis-app/build/cmis-app.jar --spring.profiles.active=dev
```

**Frontend**

```bash
cd frontend
npm install
npm run dev
```

---

## 6. Default Credentials

| User  | Password   | Role  | Notes |
|-------|------------|-------|-------|
| `admin` | `admin123` | ADMIN | Auto-created by `DataInitializer` on first launch |

The backend uses a custom `CmisUserDetailsService` that loads from `sys_user` / `sys_role` /
`sys_user_role`. Passwords are stored as BCrypt hashes.

---

## 7. Ports & Endpoints

| Service       | Port | URL                          |
|---------------|------|------------------------------|
| Frontend (Vite dev) | 3000 | http://127.0.0.1:3000  |
| Backend (Spring Boot) | 8080 | http://127.0.0.1:8080  |
| MySQL         | 3306 | `jdbc:mysql://127.0.0.1:3306/cmis` |

Vite dev server proxies `/api/**` to the backend:

```js
// vite.config.js
server: {
  host: '127.0.0.1',  // force IPv4 (avoid Windows resolving localhost to [::1])
  port: 3000,
  proxy: {
    '/api': { target: 'http://127.0.0.1:8080', changeOrigin: true }
  }
}
```

Sample API:

```bash
# Login -> returns { code, message, data: { token, user } }
curl -X POST http://127.0.0.1:8080/api/auth/login \
     -H "Content-Type: application/json" \
     -d '{"username":"admin","password":"admin123"}'

# Authenticated call (Bearer token)
curl http://127.0.0.1:8080/api/projects \
     -H "Authorization: Bearer <token>"
```

---

## 8. Configuration

All backend configuration lives in `backend/cmis-app/src/main/resources/application.yml`:

- `spring.profiles.active=dev` by default (uses `127.0.0.1:3306` and `root/root`)
- `prod` profile reads `DB_HOST` / `DB_PORT` / `DB_NAME` / `DB_USER` / `DB_PWD` from the environment
- JWT secret is at `cmis.security.jwt.secret` (Base64, must be at least 32 bytes after decoding)
- All `/api/**` paths are **public** during development (set in `cmis.security.permit-all`).
  Tighten this in production.

> The default `application.yml` keys use kebab-case (`jwt.secret`, `expiration-ms`, `permit-all`),
> while the Java field names in `SecurityProperties` are camelCase (`jwtSecret`, `jwtExpirationMs`,
> `permitAll`). Spring Boot's relaxed binding handles this; in production you may want to
> align the two sides for clarity.

---

## 9. Database

- Schema: `cmis`
- Charset: `utf8mb4`
- Hibernate `ddl-auto: update` -- tables are created / migrated on first start
- Soft-delete column `deleted TINYINT(1) NOT NULL DEFAULT 0` is added to every business table
- Base columns: `create_time`, `update_time` from `BaseEntity` (`@EnableJpaAuditing`)

Seeded by `docker/sql/01-test-data.sql` (4 projects, 5 suppliers, 4 labs, 10 materials, 9 acceptance orders, sampling tasks, inspection reports, links, recheck tasks).

---

## 10. Project Scripts

| File                | Purpose |
|---------------------|---------|
| `start.bat`         | Windows wrapper that invokes `start.ps1` |
| `start.ps1`         | Orchestrates MySQL + backend + frontend startup |
| `stop.bat`          | Windows wrapper for `stop.ps1` |
| `stop.ps1`          | Stops ports 3000 / 8080 and asks about MySQL |
| `seed-data.bat`     | Re-imports `01-test-data.sql` |
| `fix-bom.ps1`       | Adds UTF-8 BOM to all `*.ps1` files (for Windows CP936 users) |
| `docker-compose.yml`| Optional full stack: MySQL + Redis + MinIO + Nginx |

---

## 11. Known Issues & Notes

- **PowerShell encoding on Windows CN-locale systems**: `start.ps1` is now English-only and uses ASCII output, so it parses cleanly under both GBK and UTF-8 consoles. If you edit it, save as **UTF-8 without BOM** (or run `fix-bom.ps1` first).
- **`Hibernate.dialect` deprecation**: `org.hibernate.dialect.MySQL8Dialect` is deprecated in Hibernate 6.4; the new default `MySQLDialect` is selected automatically. A warning is logged but startup is unaffected.
- **Composite-id classes** (`UserRole$PK`, `RoleMenu$PK`) currently rely on default `equals`/`hashCode`. They work but trigger a Hibernate warning.
- **Vite + Windows**: The dev server is pinned to `127.0.0.1` to avoid Windows resolving `localhost` to IPv6 `[::1]`, which previously caused `127.0.0.1` connections to be refused.
- **First-time `mvn package`**: takes 1-3 minutes (downloading dependencies). Subsequent builds are incremental.
- **`admin` user** is recreated automatically by the `DataInitializer` whenever `sys_user` is empty. Change the password before any real deployment.

---

## 12. License & Credits

This is a teaching / demonstration project. No warranty. Use at your own risk.

Maintained by the CMIS project team. Backend uses Spring Boot, frontend uses Element Plus and ECharts -- both under their respective open-source licenses.
