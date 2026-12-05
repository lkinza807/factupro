package factupro.rest;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/** Point d'entrée JAX-RS : toutes les ressources sont servies sous /api (Jersey les détecte par scan). */
@ApplicationPath("/api")
public class RestApplication extends Application {
}
