# OneWish Cafe Management System

OneWish is a full-stack cafe ordering and management application for a college project demonstration. It uses a Java Servlet/JSP web application, JDBC, and MySQL to display the cafe menu, manage a customer order, store contact messages, and provide protected admin tools.

## Project objectives

- Demonstrate a complete browser-to-server-to-database request flow.
- Let customers browse/search the menu, add items to a session bag, place an order, and track it by reference.
- Let cafe admins manage menu availability and update order status.
- Practice relational database design, prepared SQL, validation, authentication, and deployment configuration.

## Features and modules

### Customer

- Onewish-branded responsive home, story, menu, item, cart, checkout, tracking, and contact pages.
- Database-backed menu search, category filtering, and price sorting.
- Session-based cart with quantity changes and removal.
- Guest pickup/delivery checkout with server-side price/availability checks and transactional order/item snapshots.
- Order tracking by private high-entropy order reference.
- Contact form stored in MySQL.

### Admin

- Admin sign-in/out using BCrypt password hashes.
- Protected admin page and JSON routes.
- Order list with status/date filters and status updates.
- Create/edit menu items and change item availability.

### Existing project scope

This version does not include customer accounts, online payments, cafe table management, category CRUD, or configured tax/discount billing. Orders are guest orders; payment is collected at pickup/delivery. Menu items can be deactivated. Hard deletion is not exposed so order history can retain its item snapshots.

## Technology stack

- Java 17 bytecode, Jakarta Servlets 6, JSP 3.1, Apache Tomcat 10.1
- JDBC with MySQL 8 support and optional embedded H2 demo mode
- Maven WAR build, Docker multi-stage build
- JSP/HTML, CSS, vanilla JavaScript
- Optional static Netlify storefront: plain HTML/CSS/JavaScript; no frontend framework or `package.json` is needed
- JUnit 5 unit tests

## Architecture

The primary application runs as a Java WAR:

```text
Browser → Tomcat → Servlet → DAO/JDBC → MySQL
                    └────→ JSP response → Browser
```

The optional Netlify storefront calls the Java JSON API:

```text
Browser → static HTML/CSS/JavaScript → /api/* Servlet → DAO/JDBC → MySQL
```

The server re-reads menu prices and availability during checkout. It does not trust browser-supplied prices. Database queries use prepared statements. State-changing forms/API requests use CSRF tokens. Admin passwords are stored as BCrypt hashes.

## Database

`database/schema.sql` creates users, categories, menu items, orders, order items, and contact messages with keys and constraints. `database/seed.sql` provides 25 sample menu items across 9 categories. For a Render Free college demo, set `DEMO_MODE=true` to automatically initialize the existing schema and seed in an embedded H2 database. Demo data is in memory and resets on every process restart or spin-down; do not store real customer data in demo mode. Normal MySQL/JDBC remains supported by default.

## Project structure

```text
database/                       MySQL schema and sample menu
netlify/site/                   Optional static storefront source
netlify/build.mjs                Static site build and API proxy configuration
src/main/java/in/onewish/
  config/                        JDBC settings and admin bootstrap
  dao/                           Prepared JDBC queries
  model/                         Menu model and order math
  web/                           Servlets, filters, API and session helpers
src/main/webapp/WEB-INF/views/   JSP pages
src/main/webapp/assets/          Onewish CSS and JavaScript
src/test/java/                   Unit tests
Dockerfile                       Maven build + Tomcat 10.1 runtime
RAILWAY_DEPLOYMENT.md            Railway recovery/deployment checklist
RENDER_DEPLOYMENT.md             Render deployment and database setup checklist
render.yaml                      Render Free app Blueprint (external MySQL-compatible DB)
NETLIFY_DEPLOYMENT.md            Optional static storefront instructions
```

## Requirements

- JDK 17 or later (the build targets Java 17)
- Maven 3.9 or later
- MySQL 8
- Tomcat 10.1 for running the WAR outside Docker
- Node 20.11 or later only if building the optional Netlify storefront

## Local setup and run

1. Create a local MySQL database and load the schema/sample menu:

   ```sh
   mysql -u root -p -e "CREATE DATABASE onewish_db CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;"
   mysql -u root -p onewish_db < database/schema.sql
   mysql -u root -p onewish_db < database/seed.sql
   ```

2. Copy `.env.example` to `.env`. Set local values privately; `.env` is Git-ignored. You can export them in Terminal with:

   ```sh
   set -a
   source .env
   set +a
   ```

   For local MySQL, set `DB_URL`, `DB_USER`, and `DB_PASSWORD`, or leave `DB_URL` empty and set `MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER`, and `MYSQLPASSWORD`. Never commit real values.

3. Build and run the available tests:

   ```sh
   mvn clean package
   ```

4. Deploy the generated `target/onewish.war` to Tomcat as `webapps/ROOT.war` and start Tomcat:

   ```sh
   cp target/onewish.war "$CATALINA_HOME/webapps/ROOT.war"
   "$CATALINA_HOME/bin/catalina.sh" run
   ```

   Open [http://localhost:8080/](http://localhost:8080/). The app uses the root context because the WAR is named `ROOT.war`.

### Create the first admin

Set a private, valid `APP_ADMIN_EMAIL` and unique `APP_ADMIN_PASSWORD` (at least 12 characters), ensure DB settings are loaded, and run this once:

```sh
mvn -q -Dexec.mainClass=in.onewish.config.AdminBootstrap -Dexec.classpathScope=runtime org.codehaus.mojo:exec-maven-plugin:3.5.0:java
```

It stores a BCrypt hash and does not print the password. Remove the temporary `APP_ADMIN_*` variables after successful bootstrap. Admin login is `/admin/login`.

## Environment variables

See [.env.example](.env.example) for safe placeholders. The Java backend reads:

| Variable | Purpose |
| --- | --- |
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Optional explicit JDBC settings; take precedence when set |
| `MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER`, `MYSQLPASSWORD` | Railway-compatible MySQL settings |
| `DEMO_MODE` | Set `true` only for the ephemeral embedded H2 demonstration deployment |
| `APP_ADMIN_EMAIL`, `APP_ADMIN_PASSWORD` | Temporary one-time admin bootstrap only; remove after use |
| `SESSION_COOKIE_SECURE` | Set `true` in HTTPS production |
| `SESSION_COOKIE_SAME_SITE` | `Lax` by default; supports `Lax`, `Strict`, or `None` |
| `CORS_ALLOWED_ORIGIN` | Optional exact origin when the browser calls the API cross-origin |
| `BACKEND_URL`, `API_BASE_URL` | Optional static Netlify build settings; `BACKEND_URL` must be HTTPS |

Do not put passwords, tokens, or database credentials in frontend source or commit them to GitHub.

## Optional Netlify frontend

Netlify serves static files only; it cannot run this Java WAR or MySQL. After a backend is available over HTTPS:

```sh
BACKEND_URL=https://YOUR-JAVA-BACKEND.example node netlify/build.mjs
```

Netlify uses the `node netlify/build.mjs` build command and `netlify/public` publish folder from `netlify.toml`. Configure `BACKEND_URL` and `API_BASE_URL=/api` in the Netlify build environment. See [NETLIFY_DEPLOYMENT.md](NETLIFY_DEPLOYMENT.md).

## Tests

```sh
mvn test
```

Current automated tests cover database-setting parsing (3 tests), order arithmetic/quantity bounds (3 tests), and safe database initialization behavior (2 tests). The static build can be checked with:

```sh
node netlify/build.mjs
node --check netlify/public/assets/app.js
```

Unit/build success does not prove a database-backed workflow. Verify menu persistence, checkout, order tracking, contact submission, admin actions, and the deployed JSP runtime with a configured MySQL/Tomcat environment.

## Render deployment status

The [Render Blueprint](render.yaml) creates only a Free Docker web service with embedded H2 demo mode; no external database is required. See [RENDER_DEPLOYMENT.md](RENDER_DEPLOYMENT.md) for its data-reset limitation. The app is not verified live until the deployment and public HTTPS workflows are checked. The old Railway URL/database was not verified from this repository; recover/backup any data you need before switching databases.

`RAILWAY_DEPLOYMENT.md` is retained as historical recovery documentation. Railway is not the deployment target for this preparation.

## Screenshots

No project screenshots are currently included in this repository.
