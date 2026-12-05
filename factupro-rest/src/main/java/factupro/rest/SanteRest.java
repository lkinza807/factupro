package factupro.rest;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Map;

/** GET /api/sante : vérifie que le service répond (utilisé par le client JavaFX au démarrage). */
@Path("/sante")
public class SanteRest {
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response sante() {
        return Response.ok(Map.of("statut", "OK", "service", "FactuPro REST")).build();
    }
}
