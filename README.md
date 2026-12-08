# Onewish Cafe

Onewish is an existing Java 17-compatible cafe ordering and management project built with Tomcat 10.1, JSP, Jakarta Servlets, JDBC, and MySQL 8. The repository also contains an optional plain HTML/CSS/JavaScript Netlify storefront that calls the Java JSON API.

## Current recovery status

The previously used Railway URL, `https://onewish-cafe-management-production.up.railway.app`, returned Railway's `Application not found` 404 on 8 December 2026. The Railway dashboard required sign-in in this environment, so the current project, database, and deployment state could not be inspected or changed. Do not assume that this URL or its database is active. The local project is preserved; its WAR builds and the six existing unit tests pass. Core browser-to-MySQL workflows still need an available MySQL/Tomcat environment for integration verification.

The checked-in application currently includes:

- Storefront, database-backed menu search/category/price sorting, item details, session cart, validated checkout, order tracking, and contact submissions.
- Admin login with BCrypt hashes, protected admin pages/API, order listing/status updates, and menu item create/edit/availability management.
- Server-side price and availability checks, transactional order snapshots, prepared SQL statements, CSRF tokens, and secure session-cookie options.

The existing project does not include cafe table management, category CRUD, customer accounts, online payments, or configured tax/discount billing. Orders are guest orders, paid at pickup/delivery. Menu items can be deactivated; hard deletion is intentionally not exposed because order history references menu items.

## Requirements and local setup

Install JDK 17 or later, Maven 3.9+, MySQL 8, and Tomcat 10.1. The project compiles to Java 17 bytecode. Set local database connection values in your shell or a private `.env` file; `.env` is ignored by Git:

```sh
export DB_URL='jdbc:mysql://localhost:3306/onewish_db?serverTimezone=UTC'
export DB_USER='onewish_app'
export DB_PASSWORD='your-local-password'
```

Create a local database, then initialize only that local database:

```sh
mysql -u root -p -e "CREATE DATABASE onewish_db CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;"
mysql -u root -p onewish_db < database/schema.sql
mysql -u root -p onewish_db < database/seed.sql
mvn clean package
```

Copy `target/onewish.war` to Tomcat as `webapps/ROOT.war`, then start Tomcat. The app is served at `http://localhost:8080/` (not `/onewish/`). Configure `SESSION_COOKIE_SECURE=true` when serving over HTTPS.

The database settings also accept Railway's `MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER`, and `MYSQLPASSWORD` variables. Explicit `DB_URL`, `DB_USER`, and `DB_PASSWORD` take precedence where supplied.

## Initial admin setup

After the schema exists and database variables are set, provide `APP_ADMIN_EMAIL` and a private `APP_ADMIN_PASSWORD` of at least 12 characters to the environment, then run:

```sh
mvn -q -Dexec.mainClass=in.onewish.config.AdminBootstrap -Dexec.classpathScope=runtime org.codehaus.mojo:exec-maven-plugin:3.5.0:java
```

The helper stores a BCrypt hash, does not print the password, and does not replace an existing account. Remove the temporary `APP_ADMIN_*` values after successful bootstrap. Admin sign-in is at `/admin/login`.

## Build and verification

```sh
mvn clean package
```

This compiles the Java 17 WAR and runs the existing unit tests. The current tests cover database-settings parsing and order-line arithmetic. A successful Maven build does not prove JSP runtime behavior, database connectivity, or complete customer/admin workflows; test those against a configured MySQL and Tomcat instance.

## Deployment

See [RAILWAY_DEPLOYMENT.md](RAILWAY_DEPLOYMENT.md) before restoring hosting. First inspect the Railway account for the existing project and persistent database; do not create duplicate services or rerun seed data without checking backups and current menu data. The previous public URL is currently inactive. See [NETLIFY_DEPLOYMENT.md](NETLIFY_DEPLOYMENT.md) for the optional static frontend; Netlify alone cannot run the Java application or MySQL.

## Project map

- `src/main/java/in/onewish/config`: JDBC configuration and one-time admin bootstrap.
- `src/main/java/in/onewish/dao`: prepared JDBC queries.
- `src/main/java/in/onewish/model`: menu and order calculations.
- `src/main/java/in/onewish/web`: JSP/API routes, filters, and web helpers.
- `src/main/webapp/WEB-INF/views`: JSP views.
- `src/main/webapp/assets`: existing Onewish CSS and JSP browser script.
- `netlify/site`: optional static customer/admin frontend source.
- `database`: MySQL schema and sample menu.
