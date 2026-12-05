package factupro.rest;

/** Corps de PUT /factures/{id}/statut : {"statut":"EMISE"}. */
public class StatutRequest {
    private String statut;

    public StatutRequest() {}

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}
