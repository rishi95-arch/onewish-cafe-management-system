package in.onewish.config;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/** Initializes the intentionally ephemeral embedded database for a free demo deployment. */
@WebListener
public final class DemoDatabaseListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent event) {
        if (!Boolean.parseBoolean(System.getenv().getOrDefault("DEMO_MODE", "false"))) return;
        try {
            DatabaseInitializer.main(new String[]{"schema"});
            DatabaseInitializer.main(new String[]{"seed"});
            String email = System.getenv("APP_ADMIN_EMAIL");
            String password = System.getenv("APP_ADMIN_PASSWORD");
            if (email == null || email.isBlank() || password == null || password.length() < 12) {
                throw new IllegalStateException("Demo mode requires APP_ADMIN_EMAIL and APP_ADMIN_PASSWORD (12+ characters).");
            }
            AdminBootstrap.main(new String[0]);
            event.getServletContext().log("Ephemeral demo database initialized with sample menu and admin account.");
        } catch (Exception e) {
            throw new IllegalStateException("Could not initialize the demo database.", e);
        }
    }
}
