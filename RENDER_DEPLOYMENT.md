# Render Free college demo

The existing Java 17/Tomcat 10.1 application can run on Render Free using its embedded H2 database. No MySQL account or paid database is needed for the demo. The app still uses the existing Servlets, JSP views, DAOs, checkout validation, and admin routes.

## Important demo-mode data behavior

`DEMO_MODE=true` starts an in-memory H2 database in MySQL compatibility mode, applies `database/schema.sql`, seeds the 25 sample menu items, and bootstraps the admin account from environment variables. All requests on the single Render instance share this database. **Data is temporary:** orders, contact messages, menu edits, and other changes disappear whenever the Render process restarts or spins down, and sample menu data is recreated. Do not use this mode for real customer data or persistent business operations.

## Render Blueprint setup

`render.yaml` creates exactly one Docker web service on the Free plan in Singapore. It does not create a database, disk, or paid resource. In Render, connect the existing private GitHub repository, select `main`, and apply the Blueprint. Set these private service environment values when prompted:

| Key | Value |
| --- | --- |
| `DEMO_MODE` | `true` (Blueprint sets this) |
| `APP_ADMIN_EMAIL` | Your admin email |
| `APP_ADMIN_PASSWORD` | Strong unique password, 12+ characters |
| `SESSION_COOKIE_SECURE` | `true` (Blueprint sets this) |

The application stores the admin password as a BCrypt hash. Keep credentials in Render's environment settings only; never commit them or put them in frontend files. `/health` reports ready only after the embedded database is initialized. Tomcat binds to Render's `PORT` and `0.0.0.0`.

After deploy, verify the public `https://<service>.onrender.com/health`, homepage, menu, checkout, tracking, contact, and `/admin/login`. Render Free can sleep when idle, so the first request after a sleep can take time. Check the live URL before sharing it.

## If data must persist later

Set `DEMO_MODE=false` (or remove it), then provide a MySQL-compatible JDBC `DB_URL`, `DB_USER`, and `DB_PASSWORD` from a separately hosted database. For TiDB Cloud Starter, use TLS verification in `DB_URL`. The app also supports `MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER`, and `MYSQLPASSWORD`. Never change to a paid plan or enable database billing without approval.
