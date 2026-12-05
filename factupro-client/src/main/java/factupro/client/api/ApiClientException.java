package factupro.client.api;

import java.util.List;

/** Erreur renvoyée par le service REST (400, 404, 409...) ou service injoignable (status = 0). */
public class ApiClientException extends Exception {

    private final int status;

    public ApiClientException(int status, String message, List<String> details) {
        super(composer(message, details));
        this.status = status;
    }

    public int getStatus() { return status; }

    private static String composer(String message, List<String> details) {
        StringBuilder sb = new StringBuilder(message == null ? "Erreur" : message);
        if (details != null) for (String d : details) sb.append("\n - ").append(d);
        return sb.toString();
    }
}
