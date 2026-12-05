package factupro.rest;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/** Convertit une ApiException en réponse HTTP (400, 404, 409...) avec un corps JSON d'erreur. */
@Provider
public class ApiExceptionMapper implements ExceptionMapper<ApiException> {

    @Override
    public Response toResponse(ApiException e) {
        Response.Status s = Response.Status.fromStatusCode(e.getStatus());
        String raison = (s != null) ? s.getReasonPhrase() : "Erreur";
        return Response.status(e.getStatus())
                .type(MediaType.APPLICATION_JSON)
                .entity(new ApiError(e.getStatus(), raison, e.getMessage(), e.getDetails()))
                .build();
    }
}
