package ma.ensam.bankcore.portal.listener;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

/**
 * Listener applicatif & sessions du portail BankCore.
 */
@WebListener
public class PortalLifecycleListener implements ServletContextListener, HttpSessionListener {
    public static final String ACTIVE_SESSIONS_ATTR = "BANKCORE_ACTIVE_SESSIONS";
    private static final Logger LOGGER = Logger.getLogger(PortalLifecycleListener.class.getName());
    private final AtomicInteger activeSessions = new AtomicInteger(0);

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        sce.getServletContext().setAttribute(ACTIVE_SESSIONS_ATTR, activeSessions);
        LOGGER.info("BankCore Portal initialized (Servlet/JSP/JSTL + S-09/S-10/S-12 filters active)");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        LOGGER.info("BankCore Portal shutting down");
    }

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        activeSessions.incrementAndGet();
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        activeSessions.updateAndGet(v -> Math.max(0, v - 1));
    }
}
