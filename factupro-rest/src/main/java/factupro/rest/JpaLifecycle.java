package factupro.rest;

import factupro.dao.JpaUtil;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/** Ferme proprement l'EntityManagerFactory (et le pool de connexions) à l'arrêt de l'application. */
@WebListener
public class JpaLifecycle implements ServletContextListener {
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        JpaUtil.fermer();
    }
}
