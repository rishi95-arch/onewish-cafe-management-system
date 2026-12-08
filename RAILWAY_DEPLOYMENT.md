# Historical note: Railway recovery

Railway is not the selected deployment host. Current alternative-host preparation is documented in [RENDER_DEPLOYMENT.md](RENDER_DEPLOYMENT.md). This file is retained only as historical account/data recovery guidance; do not use its Railway deployment steps for the new deployment.

## Recovery status (checked 8 December 2026)

The previous public URL `https://onewish-cafe-management-production.up.railway.app` currently returns `Application not found` (HTTP 404). The Railway dashboard required account sign-in in this environment, so the existing project, service, variables, database, volume, and deployment history could not be checked. Earlier project notes identified a Railway project named `lucky-renewal`, production environment, and app service `onewish-cafe-management`; treat those names as historical until you confirm them in your account. The local Git checkout is four commits ahead of its recorded `origin/main` and has uncommitted application fixes; GitHub push previously returned HTTP 403. The deployment checklist below is conditional on first recovering the original project and database.

Do not create a second MySQL service or delete/reset a volume until you have signed into Railway, checked existing services and backups, and confirmed whether the original database can be restored. Preserve the existing volume and data. The app is not currently verified live.

## 1. Recover the existing Railway service

1. Sign in to [Railway](https://railway.com/) and inspect the existing project/services and database volume. Restore or re-enable the existing app/database if possible. Do not create replacements until you have confirmed the original data cannot be recovered.
2. If the original app service still exists, point it to this project's root `Dockerfile` source. The Docker build runs Maven tests and builds the WAR; the runtime image runs Tomcat 10.1. This local checkout's changes must be delivered to the selected build source; they are not currently pushed to GitHub.
   To deploy this local checkout without pushing to GitHub, install Railway CLI once and link it only to the recovered existing app service:

   ```sh
   npm install --global @railway/cli
   railway login
   cd /Users/rishirishi/Documents/Codex/2026-10-12/food-item-menu-for-cafe-project
   railway link
   railway status
   railway up
   ```

   In `railway link`, select the existing project, production environment, and app service shown in your account. Stop if you cannot confirm that the selected service is the original app. Do not select a new service or database as a shortcut.
3. Create a MySQL service only if the original database is unavailable and you accept any applicable usage charges. Keep it in the same Railway project/environment as the app.
4. In the app service's **Variables** page, add these reference variables, using the exact MySQL service name as the reference namespace (shown here as `MySQL`):

   ```text
   MYSQLHOST=${{MySQL.MYSQLHOST}}
   MYSQLPORT=${{MySQL.MYSQLPORT}}
   MYSQLDATABASE=${{MySQL.MYSQLDATABASE}}
   MYSQLUSER=${{MySQL.MYSQLUSER}}
   MYSQLPASSWORD=${{MySQL.MYSQLPASSWORD}}
   SESSION_COOKIE_SECURE=true
   ```

   The application converts these Railway MySQL variables to a JDBC URL. `DB_URL`, `DB_USER`, and `DB_PASSWORD` are also supported and take precedence if you prefer to provide a JDBC URL yourself. Do not set a guessed database name. The configured `MYSQLDATABASE` is the database the schema scripts will use.

5. Railway provides `PORT` for the web service. The container entrypoint configures Tomcat to listen on that port and `0.0.0.0`; do not hard-code a different `PORT`.
6. In app service **Settings → Deploy**, set **Healthcheck Path** to `/health`. This checks both the HTTP process and a live `SELECT 1` against MySQL; Railway will not route traffic until it returns 200.

Before starting/recreating services, review Railway's current pricing and volume/persistence rules in your account. Two persistent services (app and MySQL) may incur charges. Do not enable a paid plan or usage top-up without your approval.

## 2. Initialize schema and sample menu

Only if a new empty database is intentionally provisioned, take a backup of any recoverable database first. Wait until the MySQL service is healthy. Sign into Railway CLI, open Terminal in the project folder, and initialize the confirmed target database. Replace the service name with the exact name shown in your account:

```sh
railway ssh --service MySQL -- sh -lc 'mysql -u"$MYSQLUSER" -p"$MYSQLPASSWORD" "$MYSQLDATABASE"' < database/schema.sql
railway ssh --service MySQL -- sh -lc 'mysql -u"$MYSQLUSER" -p"$MYSQLPASSWORD" "$MYSQLDATABASE"' < database/seed.sql
```

The schema script uses `CREATE TABLE IF NOT EXISTS`, but the seed script updates matching sample menu records. Do not rerun the seed on an existing production database unless you have reviewed its changes and have a backup. Keep MySQL private; there is no need to open a public TCP proxy for initialization. Railway SSH requires account access and a registered SSH key.

## 3. Create the initial administrator

After the app deployment is healthy and Tomcat has unpacked `ROOT.war`:

1. In the app service's **Variables**, temporarily set `APP_ADMIN_EMAIL` and `APP_ADMIN_PASSWORD`. Use an email you control and a unique password of at least 12 characters. Do not commit these values.
2. Wait for the redeployment to become healthy, then run:

   ```sh
   railway ssh --service Onewish -- java -cp '/usr/local/tomcat/webapps/ROOT/WEB-INF/classes:/usr/local/tomcat/webapps/ROOT/WEB-INF/lib/*' in.onewish.config.AdminBootstrap
   ```

   Replace `Onewish` with the exact app service name. The helper stores a BCrypt hash, prints only whether it created or found the account, and does not change an existing account with that email.
3. Remove `APP_ADMIN_EMAIL` and `APP_ADMIN_PASSWORD` from Railway Variables and wait for the redeployment. The created admin account remains in MySQL. Sign in at `https://YOUR-RAILWAY-DOMAIN/admin/login`.

## 4. Add the public HTTPS domain and verify

1. In the app service's **Settings → Networking → Public Networking**, generate a Railway domain. Railway provisions HTTPS for its public domain.
2. Confirm the `https://...` page opens. Check the health endpoint:

   ```sh
   curl -i https://YOUR-RAILWAY-DOMAIN/health
   ```

   It should return `HTTP 200` and `ok`. Then check `/`, `/menu`, `/cart`, `/track`, `/contact`, and `/admin/login`.
3. Sign in to the admin page; add a menu item and verify it appears on `/menu`. Place a test guest order using pay-at-counter, reload its `/track?ref=...` URL, and update its status in the admin dashboard.
4. Review Railway build/deploy logs and service logs. Confirm `SESSION_COOKIE_SECURE=true`, that DB settings are reference variables (not copied secret values), and that an order remains after a redeploy. Remove test orders/customer data if required by your project policy.
5. Keep database backups enabled and test a restore. Do not treat a healthy deployment or the unit tests as proof that every live workflow works; complete the checks above against the public URL.

## Remaining verification limits

The checked-in Dockerfile and both base-image tags were reviewed, but this computer has no Docker or Podman engine, so an actual local image build/start test could not be run here. Maven compiles and tests the Java code, but it does not compile JSPs. JSP compilation, Railway's injected-port behavior, database service references, SSH initialization, and the public workflows must be verified by the first Railway deployment and checklist above.
