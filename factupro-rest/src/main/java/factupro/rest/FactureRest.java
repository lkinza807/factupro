package factupro.rest;

import factupro.dao.ClientDAO;
import factupro.dao.FactureDAO;
import factupro.metier.FactureCalculateur;
import factupro.metier.FactureValidateur;
import factupro.model.Client;
import factupro.model.Facture;
import factupro.model.LigneFacture;
import factupro.model.Statut;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Ressource REST « factures ».
 *   GET    /api/factures[?statut=&clientId=]  200
 *   GET    /api/factures/{id}                 200 / 404
 *   POST   /api/factures                      201 + Location / 400   (numéro et totaux calculés par le serveur)
 *   PUT    /api/factures/{id}                 200 / 400 / 404 / 409  (BROUILLON uniquement)
 *   PUT    /api/factures/{id}/statut          200 / 400 / 404 / 409  (transitions contrôlées)
 *   DELETE /api/factures/{id}                 204 / 404 / 409        (BROUILLON uniquement)
 */
@Path("/factures")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class FactureRest {

    private final FactureDAO dao = new FactureDAO();
    private final ClientDAO clientDao = new ClientDAO();

    @Context
    private UriInfo uriInfo;

    @GET
    public Response lister(@QueryParam("statut") String statut, @QueryParam("clientId") Long clientId) {
        Statut filtre = null;
        if (statut != null && !statut.isBlank()) filtre = lireStatut(statut);
        return Response.ok(dao.findAll(filtre, clientId)).build();
    }

    @GET
    @Path("/{id}")
    public Response lire(@PathParam("id") Long id) {
        return Response.ok(trouver(id)).build();
    }

    @POST
    public Response creer(Facture body) {
        Facture f = copieEditable(body);
        valider(f);
        FactureCalculateur.calculerTotaux(f);                 // le serveur ne fait jamais confiance aux totaux reçus
        f.setStatut(Statut.BROUILLON);
        Facture creee = dao.creer(f, f.getClient().getId());   // numéro FAC-AAAA-NNNN attribué ici
        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(creee.getId())).build();
        return Response.created(location).entity(creee).build();
    }

    @PUT
    @Path("/{id}")
    public Response modifier(@PathParam("id") Long id, Facture body) {
        Facture existante = trouver(id);
        if (existante.getStatut() != Statut.BROUILLON) {
            throw ApiException.conflict("Seule une facture BROUILLON est modifiable (statut actuel : "
                    + existante.getStatut() + ")");
        }
        Facture nouvelle = copieEditable(body);
        valider(nouvelle);
        existante.setDateEmission(nouvelle.getDateEmission());
        existante.setDateEcheance(nouvelle.getDateEcheance());
        existante.setDevise(nouvelle.getDevise());
        existante.setClient(nouvelle.getClient());
        existante.getLignes().clear();                         // anciennes lignes supprimées (orphanRemoval)
        existante.getLignes().addAll(nouvelle.getLignes());
        FactureCalculateur.calculerTotaux(existante);
        return Response.ok(dao.update(existante)).build();
    }

    @PUT
    @Path("/{id}/statut")
    public Response changerStatut(@PathParam("id") Long id, StatutRequest req) {
        if (req == null || req.getStatut() == null) {
            throw ApiException.badRequest("Corps attendu : {\"statut\":\"EMISE\"}", List.of());
        }
        Facture f = trouver(id);
        Statut cible = lireStatut(req.getStatut());
        if (!f.getStatut().peutPasserA(cible)) {
            throw ApiException.conflict("Transition interdite : " + f.getStatut() + " -> " + cible);
        }
        if (cible == Statut.EMISE) {                           // on ne peut émettre qu'une facture complète et cohérente
            valider(f);
            FactureCalculateur.calculerTotaux(f);
        }
        f.setStatut(cible);
        return Response.ok(dao.update(f)).build();
    }

    @DELETE
    @Path("/{id}")
    public Response supprimer(@PathParam("id") Long id) {
        Facture f = trouver(id);
        if (f.getStatut() != Statut.BROUILLON) {
            throw ApiException.conflict("Seule une facture BROUILLON peut être supprimée (annulez-la plutôt)");
        }
        dao.delete(id);
        return Response.noContent().build();
    }

    // ---------------------------------------------------------------- utilitaires

    private Facture trouver(Long id) {
        Facture f = dao.findById(id);
        if (f == null) throw ApiException.notFound("Facture introuvable (id=" + id + ")");
        return f;
    }

    private Statut lireStatut(String texte) {
        try {
            return Statut.valueOf(texte.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw ApiException.badRequest("Statut inconnu : " + texte, List.of("Valeurs permises : "
                    + Arrays.toString(Statut.values())));
        }
    }

    /** Ne retient que les champs saisissables ; id, numéro, statut et totaux sont décidés par le serveur. */
    private Facture copieEditable(Facture src) {
        if (src == null) throw ApiException.badRequest("Corps de requête manquant", List.of());
        Facture f = new Facture();
        f.setDateEmission(src.getDateEmission());
        f.setDateEcheance(src.getDateEcheance());
        f.setDevise(src.getDevise() == null || src.getDevise().isBlank() ? "TND" : src.getDevise().trim().toUpperCase());
        f.setClient(resoudreClient(src.getClient()));
        List<LigneFacture> lignes = new ArrayList<>();
        if (src.getLignes() != null) {
            for (LigneFacture l : src.getLignes()) {
                lignes.add(new LigneFacture(l.getDescription(), l.getQuantite(), l.getPrixUnitaireHT(), l.getTauxTva()));
            }
        }
        f.setLignes(lignes);
        return f;
    }

    private Client resoudreClient(Client c) {
        if (c == null || c.getId() == null) {
            throw ApiException.badRequest("Facture invalide", List.of("client : l'id d'un client existant est obligatoire"));
        }
        Client trouve = clientDao.findById(c.getId());
        if (trouve == null) {
            throw ApiException.badRequest("Facture invalide", List.of("client : introuvable (id=" + c.getId() + ")"));
        }
        return trouve;
    }

    private void valider(Facture f) {
        List<String> erreurs = FactureValidateur.valider(f);
        if (!erreurs.isEmpty()) throw ApiException.badRequest("Facture invalide", erreurs);
    }
}
