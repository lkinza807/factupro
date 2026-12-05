package factupro.rest;

import factupro.dao.ClientDAO;
import factupro.metier.ClientValidateur;
import factupro.model.Client;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import java.net.URI;
import java.util.List;

/**
 * Ressource REST « clients ».  URI = noms au pluriel, verbes HTTP = actions, JSON = représentation.
 *   GET    /api/clients[?q=...]  200      liste (recherche facultative)
 *   GET    /api/clients/{id}     200/404  un client
 *   POST   /api/clients          201 + Location / 400 / 409
 *   PUT    /api/clients/{id}     200 / 400 / 404 / 409
 *   DELETE /api/clients/{id}     204 / 404 / 409 (client déjà facturé)
 */
@Path("/clients")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ClientRest {

    private final ClientDAO dao = new ClientDAO();

    @Context
    private UriInfo uriInfo;

    @GET
    public Response lister(@QueryParam("q") String q) {
        return Response.ok(dao.findAll(q)).build();
    }

    @GET
    @Path("/{id}")
    public Response lire(@PathParam("id") Long id) {
        return Response.ok(trouver(id)).build();
    }

    @POST
    public Response creer(Client body) {
        Client c = copier(body);
        verifier(c, null);
        dao.save(c);
        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(c.getId())).build();
        return Response.created(location).entity(c).build();          // 201 Created + en-tête Location
    }

    @PUT
    @Path("/{id}")
    public Response modifier(@PathParam("id") Long id, Client body) {
        Client existant = trouver(id);                                   // 404 si absent
        Client nouveau = copier(body);
        verifier(nouveau, id);
        existant.setNom(nouveau.getNom());
        existant.setMatriculeFiscal(nouveau.getMatriculeFiscal());
        existant.setEmail(nouveau.getEmail());
        existant.setAdresse(nouveau.getAdresse());
        return Response.ok(dao.update(existant)).build();
    }

    @DELETE
    @Path("/{id}")
    public Response supprimer(@PathParam("id") Long id) {
        trouver(id);                                                     // 404 si absent
        if (dao.countFactures(id) > 0) {
            throw ApiException.conflict("Ce client a des factures : suppression impossible");
        }
        dao.delete(id);
        return Response.noContent().build();                             // 204 No Content
    }

    // ---------------------------------------------------------------- utilitaires

    private Client trouver(Long id) {
        Client c = dao.findById(id);
        if (c == null) throw ApiException.notFound("Client introuvable (id=" + id + ")");
        return c;
    }

    /** Ne retient que les champs modifiables par le client de l'API (jamais l'id du corps). */
    private Client copier(Client src) {
        if (src == null) throw ApiException.badRequest("Corps de requête manquant", List.of());
        Client c = new Client();
        c.setNom(src.getNom() == null ? null : src.getNom().trim());
        c.setMatriculeFiscal(src.getMatriculeFiscal() == null ? null : src.getMatriculeFiscal().trim().toUpperCase());
        c.setEmail(src.getEmail() == null || src.getEmail().isBlank() ? null : src.getEmail().trim());
        c.setAdresse(src.getAdresse());
        return c;
    }

    private void verifier(Client c, Long exclureId) {
        List<String> erreurs = ClientValidateur.valider(c);
        if (!erreurs.isEmpty()) throw ApiException.badRequest("Client invalide", erreurs);
        if (dao.existsByMatricule(c.getMatriculeFiscal(), exclureId)) {
            throw ApiException.conflict("Un client avec ce matricule fiscal existe déjà");
        }
    }
}
