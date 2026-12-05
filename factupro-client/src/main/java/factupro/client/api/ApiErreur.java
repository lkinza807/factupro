package factupro.client.api;

import java.util.ArrayList;
import java.util.List;

/** Corps JSON d'erreur renvoyé par le service REST (voir ApiError côté serveur). */
public class ApiErreur {
    private int status;
    private String erreur;
    private String message;
    private List<String> details = new ArrayList<>();

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
    public String getErreur() { return erreur; }
    public void setErreur(String erreur) { this.erreur = erreur; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public List<String> getDetails() { return details; }
    public void setDetails(List<String> details) { this.details = details; }
}
