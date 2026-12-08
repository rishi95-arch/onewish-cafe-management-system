# Zero-cost Render deployment (Java app only)

This Blueprint creates only the existing Dockerized Java 17/Tomcat 10.1 app on Render Free. The database must be an external MySQL-compatible free service such as TiDB Cloud Starter; this repository does not create a database or incur database charges. Do not select a paid plan, disk, add-on, or quota upgrade. Render Free services can sleep after inactivity and have limited monthly hours/resources; they are suitable for a demo, not an always-on production guarantee.

## Deploy

1. Create a TiDB Cloud Starter instance using its free quota. Leave any spend/paid quota upgrade disabled. Copy its public endpoint host, port (normally 4000), database name, username, and password from the TiDB connection panel. Do not put secrets in GitHub.
2. In Render, select **New → Blueprint**, connect the private `rishi95-arch/onewish-cafe-management-system` repository, branch `main`, and review `render.yaml`. It creates exactly one `free` web service and no database or disk. If Render asks for secrets, enter them only in its dashboard.
3. Set the app's environment variables:

   - `DB_URL` = `jdbc:mysql://<TIDB_HOST>:4000/<DATABASE>?sslMode=VERIFY_IDENTITY&serverTimezone=UTC&connectTimeout=10000&socketTimeout=10000`
   - `DB_USER` = TiDB username
   - `DB_PASSWORD` = TiDB password
   - `SESSION_COOKIE_SECURE` = `true`

   Use TiDB's exact endpoint, port, database, username and TLS instructions from its dashboard. Keep the three DB values private. The application uses TLS verification for the public TiDB endpoint.
4. In TiDB network access, temporarily allow your Mac's current public IP for database initialization. After the Render service exists, allow the outbound IP ranges shown for the service's Singapore region. Do not buy dedicated IPs. Remove the temporary Mac IP afterward if desired.
5. Render Free has no interactive Shell. From this project folder on your Mac, run the schema helper against the same TiDB database after setting `DB_URL`, `DB_USER`, and `DB_PASSWORD` in your local shell (do not paste secrets into chat or commit them):

   ```sh
   mvn -q -Dexec.mainClass=in.onewish.config.DatabaseInitializer -Dexec.args=schema -Dexec.classpathScope=runtime org.codehaus.mojo:exec-maven-plugin:3.5.0:java
   ```

   For a new empty database only, run the same command with `-Dexec.args=seed`. The seed helper refuses to run when application tables contain records. Never run seed on a database with real orders.
6. Create the admin locally, once, with the same DB environment plus `APP_ADMIN_EMAIL` and a strong `APP_ADMIN_PASSWORD` (12+ chars). Run:

   ```sh
   mvn -q -Dexec.mainClass=in.onewish.config.AdminBootstrap -Dexec.classpathScope=runtime org.codehaus.mojo:exec-maven-plugin:3.5.0:java
   ```

   The helper stores a BCrypt hash. Keep the password private; it is not printed. Remove `APP_ADMIN_EMAIL` and `APP_ADMIN_PASSWORD` from the shell after success. The app uses the stored admin credentials for later login.
7. Wait for deployment and check `https://<render-service>.onrender.com/health`, home, menu and `/admin/login`. A healthy deployment requires DB schema to exist. Free instances may sleep; first request after sleep can take around a minute.

## Cost and limitations

Render Free includes 750 instance hours per workspace per month; free web services sleep after 15 minutes idle, use ephemeral filesystems, and have limited CPU/RAM. Do not store uploads or the database on the Render filesystem. TiDB Starter has finite free quotas; when reached, connections may be denied/throttled until reset. Do not enable paid overage. Check both providers' current dashboards and terms before proceeding. This configuration is intended to remain at ₹0 and may become unavailable or sleep when quotas are exhausted.

## Current status

This file and Blueprint prepare deployment only. No Render app or TiDB database has been provisioned by this repository yet. Do not call the website live until the app service is deployed and the public HTTPS health/menu/admin checks succeed.
