# Facility Manager

## Overview

This repository contains a **facility / asset management** web application: a **Spring Boot** REST API, a **static HTML/CSS/JavaScript** frontend (served from `frontend/dist` or source pages), and an optional **SQL Sync Server** (Node.js) that proxies API traffic and can auto-export MySQL schema to SQL files after write operations.

It is **not** a React + Tailwind stack; the UI is classic multi-page HTML with shared assets under `frontend/public`.

---

## Getting Started

Follow these instructions to get a copy of the project up and running on your local machine for **development** and **testing**.

### Prerequisites

| Tool | Version / notes |
|------|-----------------|
| **Node.js** | 18 or later (for `sql-sync-server`; optional if you only run backend + static frontend) |
| **npm** | Comes with Node (for `sql-sync-server`) |
| **JDK** | **21** (`JAVA_HOME` must point to JDK 21) |
| **Maven** | 3.9+ |
| **MySQL** | 8.x |
| **Redis** | 6+ (required by the backend for captcha and token storage) |
| **MySQL client** | `mysql` CLI recommended to import migrations; **`mysqldump`** on `PATH` if you use SQL Sync Server’s default export mode |

An IDE (IntelliJ IDEA, Eclipse, or VS Code with Java extensions) is optional.

**Backend libraries** (declared in `backend/pom.xml`): Spring Boot 4 (Web MVC, Data JPA, Security, Data Redis), Hibernate/JPA, MySQL driver, MapStruct, Springdoc OpenAPI (Swagger UI).

---

## Installation

1. **Clone** the repository to your local machine:

   ```bash
   git clone <your-repository-url>
   ```

2. **Navigate** into the project directory (repository root):

   ```bash
   cd Facility_manager_project
   ```

3. **Create the MySQL database** (name matches `backend/src/main/resources/application.yml` by default):

   ```sql
   CREATE DATABASE asset_management
     CHARACTER SET utf8mb4
     COLLATE utf8mb4_unicode_ci;
   ```

4. **Import SQL migrations** in order:

   ```bash
   mysql -u root -p asset_management < backend/src/main/resources/db/migration/V1__init.sql
   mysql -u root -p asset_management < backend/src/main/resources/db/migration/V2__create_user.sql
   ```

   Hibernate `ddl-auto` is `none`; schema is managed by these scripts.

5. **Start Redis** on `127.0.0.1:6379` (or set `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD` to match your environment).

6. **Backend — install dependencies** (Maven downloads dependencies automatically on first run):

   ```bash
   cd backend
   mvn -q -DskipTests dependency:go-offline
   ```

   Adjust `spring.datasource.*` in `application.yml` (or use `MYSQL_PASSWORD` and related env vars) so the app can reach MySQL.

7. **Optional — SQL Sync Server:**

   ```bash
   cd sql-sync-server
   npm install
   ```

8. **Frontend — static UI:** the checked-in production bundle lives under `frontend/dist`. You do not need `npm install` at the repo root unless you add a `package.json` there. To preview the UI, use any static file server (see **Available Scripts** below).

---

## Available Scripts

### Backend (`backend/`)

Run these from the `backend` directory.

| Command | Description |
|---------|-------------|
| `mvn spring-boot:run` | Runs the Spring Boot app in development mode. Default API base: **http://localhost:8080**. Health: `/api/health`. Swagger UI: `/swagger-ui/index.html`. |
| `mvn -DskipTests package` | Builds the executable JAR under `target/` (e.g. `facility-manager-backend-0.0.1-SNAPSHOT.jar`). |
| `java -jar target/facility-manager-backend-0.0.1-SNAPSHOT.jar` | Runs the packaged JAR (after `package`). |
| `mvn -q -DskipTests compile` | Compiles Java sources without running tests (similar in spirit to a typecheck gate). |

Main class: `com.facilitymanager.UngDungHeThong`.

If `mvn compile` fails with missing types (e.g. `MenuVo`, `User`, `UserRepository`), your checkout is incomplete compared to the upstream branch—restore the missing Java files or sync again before `spring-boot:run`.

---

### Frontend (static)

There is **no** root `package.json` in `frontend/` in this workspace; the UI is shipped as static files.

| Command (from repository root) | Description |
|--------------------------------|-------------|
| `npx --yes serve frontend/dist -p 5173` | Serves the production build. Open the URL printed in the terminal (port may vary). Use this to verify the UI against a running backend. |

**API base URL:** `frontend/public/assets/js/api/giaoDienApi.js` defaults to `http://<page-host>:8080`. To use the SQL Sync proxy on port **8081**, set this **before** loading that script:

```html
<script>window.API_CO_SO = 'http://localhost:8081';</script>
```

---

### SQL Sync Server (`sql-sync-server/`)

Run from the `sql-sync-server` directory after `npm install`.

| Command | Description |
|---------|-------------|
| `npm start` | Runs `node server.js` — proxy on **http://localhost:8081** → Spring Boot **8080**, optional auto-export of SQL after successful writes. |
| `npm run dev` | Same server with **nodemon** (reload on file changes). |

On Windows, you can pass the MySQL password for the sync process:

```powershell
$env:DB_PASS = "your_mysql_password"
npm start
```

(`server.js` reads `process.env.DB_PASS` or falls back to a default—avoid committing real passwords.)

---

## Suggested dev startup order

1. MySQL (migrations applied)  
2. Redis  
3. `mvn spring-boot:run` in `backend/`  
4. *(Optional)* `npm start` in `sql-sync-server/`  
5. Static server on `frontend/dist/` and open the app in the browser  

---

## Further documentation

- `backend/README.md` — Java package layout  
- `frontend/pages/API_CONTRACT.md` — form fields ↔ API mapping  
- `database/mysql/README.md` — MySQL script notes  

---

## License

Set according to your organization (no default license file is implied here).
