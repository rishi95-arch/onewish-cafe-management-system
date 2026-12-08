# Render deployment (prepared, not yet deployed)

This repository contains a Render Blueprint for the existing Java 17/Tomcat 10.1 application and a private MySQL 8.4 service. It is configuration only: no Render resources have been created and the app is not live there.

## Cost and persistence

Render's current public pricing lists the web service plan `1c-2g` at $25/month, the private-service `0.5c-512mb` plan at $7/month, and persistent disks at $0.25/GB/month. This Blueprint requests a 10 GB database disk, about $2.50/month. The baseline is therefore about **$34.50/month**, before bandwidth/other usage or taxes. Review the current [Render pricing](https://render.com/pricing) before applying it. The free web tier is not suitable for an always-on app, and Render's self-hosted MySQL needs paid compute and persistent storage.

The database is a self-managed MySQL Docker image, not a managed MySQL product. You must maintain database-aware backups and test restores. Render specifically advises against restoring MySQL using a disk snapshot. A database disk also means a single service instance and short downtime during redeploys.

## Before creating anything

1. Sign into the existing Railway account and determine whether its MySQL volume/data can be recovered. The old public Railway URL returned 404, but that does **not** prove that its database is gone.
2. If old records matter, create and verify a `mysqldump` backup before changing or abandoning the old service. Do not apply the sample seed to a recovered production database.
3. Confirm you accept the Render charges above. Do not click **Apply** in Render until both data recovery and cost are understood.
4. Push the reviewed source and this Blueprint to the existing GitHub repository. The local branch currently has commits not present on GitHub, and the previous push was rejected because GitHub credentials were invalid. Do not force-push.

## Deploy after GitHub access is fixed and charges are approved

1. In Render, choose **New → Blueprint**, connect `rishi95-arch/onewish-cafe-management`, select `main`, and review the services before applying. The Blueprint creates one public Java web service and one private MySQL service with a 10 GB persistent disk. It does not attach to Railway or import Railway data automatically.
2. Confirm the selected plans/region and resulting monthly amount. Only then apply the Blueprint. Render generates the MySQL passwords and passes the application DB credentials through private service references; no passwords are stored in this repository.
3. The web service health check is `/health`, which returns 200 only when the application can execute `SELECT 1` against MySQL. Tomcat's existing Docker entrypoint uses Render's assigned `PORT` and listens on `0.0.0.0`.
4. From the **onewish-cafe-app** service Shell, apply schema once with:

   ```sh
   java -cp '/usr/local/tomcat/webapps/ROOT/WEB-INF/classes:/usr/local/tomcat/webapps/ROOT/WEB-INF/lib/*' in.onewish.config.DatabaseInitializer schema
   ```

   The utility uses the app's DB environment variables and the SQL file copied into the image. Seed sample menu items only if desired, and only for a newly initialized empty application database:

   ```sh
   java -cp '/usr/local/tomcat/webapps/ROOT/WEB-INF/classes:/usr/local/tomcat/webapps/ROOT/WEB-INF/lib/*' in.onewish.config.DatabaseInitializer seed
   ```

   The seed helper refuses to run if any application table already contains rows. Back up before any seed attempt; the script updates matching sample items.
5. Create the initial admin only after schema setup. In the app service's **Environment** settings, temporarily add `APP_ADMIN_EMAIL` and a unique `APP_ADMIN_PASSWORD` (at least 12 characters), save and wait for that redeploy. Then run in the app service Shell:

   ```sh
   java -cp '/usr/local/tomcat/webapps/ROOT/WEB-INF/classes:/usr/local/tomcat/webapps/ROOT/WEB-INF/lib/*' in.onewish.config.AdminBootstrap
   ```

   Keep the values in Render's dashboard only; never paste them into chat or commit them. Remove both bootstrap variables after the helper reports success and wait for the redeploy. Admin login is `/admin/login`.
6. Verify the `/health` response, public HTTPS home/menu, admin login, menu edits, a disposable checkout/order, tracking, and status changes. Then confirm records survive a service restart. A green deployment badge alone is not end-to-end verification.

## Current blockers and project scope

- GitHub `origin/main` is six commits behind the local `main`; the push failed with `Invalid username or token`. The new GitHub connection must be authorized before upload or Render's Git deploy can proceed.
- Railway account/database recovery has not been verified. No database dump was available in the project folder during this preparation, so migration of any old data remains unverified.
- Existing application does not implement cafe table management, category create/edit/delete, or tax/discount billing. The current README and project guide list those limitations. They need defined behavior and code/database changes before claiming those requested workflows are complete.
- No Render service or public URL has been created or tested. The app remains **not verified live on Render**.
