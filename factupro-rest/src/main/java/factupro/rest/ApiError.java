package factupro.rest;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/** Corps JSON uniforme de toutes les erreurs : {status, erreur, message, details[], horodatage}. */
public class ApiError {
    private int status;
    private String erreur;
    private String message;
    private List<String> details = new ArrayList<>();
    private String horodatage = OffsetDateTime.now().toString();

    public ApiError() {}

    public ApiError(int status, String erreur, String message, List<String> details) {
        this.status = status;
        this.erreur = erreur;
        this.message = message;
        if (details != null) this.details = details;
    }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
    public String getErreur() { return erreur; }
    public void setErreur(String erreur) { this.erreur = erreur; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public List<String> getDetails() { return details; }
    public void setDetails(List<String> details) { this.details = details; }
    public String getHorodatage() { return horodatage; }
    public void setHorodatage(String horodatage) { this.horodatage = horodatage; }
}
