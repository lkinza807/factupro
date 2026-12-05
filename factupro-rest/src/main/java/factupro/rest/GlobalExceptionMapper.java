package factupro.rest;

import jakarta.persistence.PersistenceException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.hibernate.exception.ConstraintViolationException;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Filet de sécurité : aucune erreur technique ne doit fuiter sous forme de page HTML ou de stack trace. */
@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOG = Logger.getLogger(GlobalExceptionMapper.class.getName());

    @Override
    public Response toResponse(Throwable t) {
        // Erreurs HTTP déjà prévues par JAX-RS (404 sur URI inconnue, 405, 415...)
        if (t instanceof WebApplicationException wae) {
            int code = wae.getResponse().getStatus();
            return reponse(code, "Requête non traitable", wae.getMessage());
        }
        // Contrainte de la base violée (unicité, clé étrangère...) -> 409 Conflict
        if (contient(t, ConstraintViolationException.class)) {
            return reponse(409, "Conflit", "Opération refusée : elle viole une contrainte de la base de données");
        }
        // JSON mal formé ou de mauvais type -> 400 Bad Request
        if (contient(t, jakarta.json.bind.JsonbException.class)) {
            return reponse(400, "Requête invalide", "Corps JSON invalide : " + racine(t).getMessage());
        }
        if (t instanceof PersistenceException) {
            LOG.log(Level.SEVERE, "Erreur de persistance", t);
            return reponse(500, "Erreur interne", "Erreur d'accès à la base de données");
        }
        LOG.log(Level.SEVERE, "Erreur inattendue", t);
        return reponse(500, "Erreur interne", "Une erreur inattendue s'est produite");
    }

    private static Response reponse(int code, String erreur, String message) {
        return Response.status(code).type(MediaType.APPLICATION_JSON)
                .entity(new ApiError(code, erreur, message, List.of())).build();
    }

    private static boolean contient(Throwable t, Class<? extends Throwable> type) {
        for (Throwable c = t; c != null; c = (c.getCause() == c ? null : c.getCause())) {
            if (type.isInstance(c)) return true;
        }
        return false;
    }

    private static Throwable racine(Throwable t) {
        Throwable c = t;
        while (c.getCause() != null && c.getCause() != c) c = c.getCause();
        return c;
    }
}
