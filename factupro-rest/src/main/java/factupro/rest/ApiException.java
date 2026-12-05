package factupro.rest;

import java.util.List;

/** Erreur « attendue » du service : porte directement le code HTTP à renvoyer. */
public class ApiException extends RuntimeException {

    private final int status;
    private final List<String> details;

    public ApiException(int status, String message, List<String> details) {
        super(message);
        this.status = status;
        this.details = details;
    }

    public int getStatus() { return status; }
    public List<String> getDetails() { return details; }

    public static ApiException badRequest(String message, List<String> details) {
        return new ApiException(400, message, details);
    }

    public static ApiException notFound(String message) {
        return new ApiException(404, message, List.of());
    }

    public static ApiException conflict(String message) {
        return new ApiException(409, message, List.of());
    }
}
