package factupro.client.api;

import factupro.model.Client;
import factupro.model.Facture;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;

import java.lang.reflect.Type;
import java.net.ConnectException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Consommation du service REST avec java.net.http.HttpClient + JSON-B.
 * Chaque méthode correspond à un endpoint (verbe + URI) et traduit les codes HTTP d'erreur en exception.
 */
public class RestClient {

    private static final Type LISTE_CLIENTS = new ArrayList<Client>() { }.getClass().getGenericSuperclass();
    private static final Type LISTE_FACTURES = new ArrayList<Facture>() { }.getClass().getGenericSuperclass();

    private final String base;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final Jsonb jsonb = JsonbBuilder.create();

    public RestClient(String base) {
        this.base = base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
    }

    public String getBase() { return base; }

    // ------------------------------------------------------------------ clients
    public List<Client> clients(String q) throws Exception {
        String chemin = "/clients" + (q == null || q.isBlank() ? "" : "?q=" + URLEncoder.encode(q, StandardCharsets.UTF_8));
        return envoyer("GET", chemin, null, LISTE_CLIENTS);
    }

    public Client creerClient(Client c) throws Exception {
        return envoyer("POST", "/clients", c, Client.class);
    }

    public Client modifierClient(Client c) throws Exception {
        return envoyer("PUT", "/clients/" + c.getId(), c, Client.class);
    }

    public void supprimerClient(long id) throws Exception {
        envoyer("DELETE", "/clients/" + id, null, null);
    }

    // ------------------------------------------------------------------ factures
    public List<Facture> factures(String statut) throws Exception {
        String chemin = "/factures" + (statut == null || statut.isBlank() ? "" : "?statut=" + statut);
        return envoyer("GET", chemin, null, LISTE_FACTURES);
    }

    public Facture creerFacture(Facture f) throws Exception {
        return envoyer("POST", "/factures", f, Facture.class);
    }

    public Facture modifierFacture(Facture f) throws Exception {
        return envoyer("PUT", "/factures/" + f.getId(), f, Facture.class);
    }

    public void supprimerFacture(long id) throws Exception {
        envoyer("DELETE", "/factures/" + id, null, null);
    }

    public Facture changerStatut(long id, String statut) throws Exception {
        return envoyer("PUT", "/factures/" + id + "/statut", Map.of("statut", statut), Facture.class);
    }

    // ------------------------------------------------------------------ moteur HTTP
    private <T> T envoyer(String verbe, String chemin, Object corps, Type type) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(base + chemin))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json");
        HttpRequest.BodyPublisher publisher = HttpRequest.BodyPublishers.noBody();
        if (corps != null) {
            b.header("Content-Type", "application/json");
            publisher = HttpRequest.BodyPublishers.ofString(jsonb.toJson(corps), StandardCharsets.UTF_8);
        }
        HttpResponse<String> r;
        try {
            r = http.send(b.method(verbe, publisher).build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (ConnectException e) {
            throw new ApiClientException(0, "Service REST injoignable (" + base + "). Tomcat est-il démarré ?", List.of());
        }
        if (r.statusCode() >= 400) throw erreur(r);
        if (type == null || r.statusCode() == 204 || r.body() == null || r.body().isBlank()) return null;
        return jsonb.fromJson(r.body(), type);
    }

    private ApiClientException erreur(HttpResponse<String> r) {
        try {
            ApiErreur e = jsonb.fromJson(r.body(), ApiErreur.class);
            return new ApiClientException(r.statusCode(), "HTTP " + r.statusCode() + " - " + e.getMessage(), e.getDetails());
        } catch (Exception ignore) {
            return new ApiClientException(r.statusCode(), "HTTP " + r.statusCode(), List.of());
        }
    }
}
