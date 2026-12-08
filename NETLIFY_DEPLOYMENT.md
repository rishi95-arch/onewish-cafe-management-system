# Optional Netlify storefront

The existing Java 17 / Tomcat 10.1 / JSP / JDBC / MySQL app remains the full-stack application. Netlify serves only the optional static HTML/CSS/JavaScript storefront in `netlify/site`; it cannot run the WAR or MySQL. The static storefront needs a reachable Java `/api/*` backend for menu, cart, checkout, tracking, contact, and team tools.

## Build and source files

The tracked source is `netlify/site/`. `netlify/build.mjs` copies that source and the existing Onewish CSS into the generated, Git-ignored `netlify/public/` directory. It writes `assets/config.js` and `_redirects` at build time. Netlify configuration is in `netlify.toml`; no frontend framework or package install is required (Node 20.11+ is recommended for `import.meta.dirname`).

Build locally with:

```sh
node netlify/build.mjs
node --check netlify/public/assets/app.js
```

Do not upload or commit generated output, `target/`, WAR files, `.env`, database credentials, or admin credentials. `netlify/site/` is source and must remain tracked.

## API and session configuration

After a Java backend is reachable over HTTPS, set Netlify build environment variables:

```text
BACKEND_URL=https://YOUR-JAVA-BACKEND.example
API_BASE_URL=/api
```

The build creates a same-origin `/api/*` proxy to the backend, which allows browser sessions to use the Netlify origin. Keep the backend's session cookie `Secure`, `HttpOnly`, and `SameSite=Lax`. This proxy setup does not require broad CORS. If the browser calls the API directly instead, set `API_BASE_URL` to the HTTPS backend origin and set the backend's `CORS_ALLOWED_ORIGIN` to the exact Netlify origin; cross-site cookie rules may differ by browser.

The previously used Railway URL `https://onewish-cafe-management-production.up.railway.app` returned `Application not found` on 8 December 2026. Do not deploy a static site with that value until the backend has been recovered and its HTTPS health endpoint is verified. The static app displays a clear backend-unavailable message when its API configuration is missing.

## Release checks

1. Confirm the Java backend's `/health` endpoint and `/api/menu` work over HTTPS.
2. Add the actual backend URL to Netlify build variables and deploy the static site.
3. Verify `/`, `/menu`, item details, cart, checkout validation, order tracking, contact, and admin sign-in in a browser.
4. Check browser console/network requests and verify the session cookie is sent. Never place database/admin secrets in Netlify's frontend build variables or JavaScript.
