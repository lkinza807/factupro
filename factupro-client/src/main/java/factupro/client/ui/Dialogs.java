package factupro.client.ui;

import factupro.client.api.ApiClientException;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Region;

/** Messages utilisateur : résultats, avertissements et ERREURS présentées clairement (B3). */
public final class Dialogs {

    private static Label barreEtat;

    private Dialogs() {}

    public static void lierBarreEtat(Label l) { barreEtat = l; }

    public static void etat(String message) {
        if (barreEtat != null) Platform.runLater(() -> barreEtat.setText(message));
    }

    public static void info(String titre, String texte) {
        afficher(Alert.AlertType.INFORMATION, titre, texte);
    }

    public static void avertir(String texte) {
        afficher(Alert.AlertType.WARNING, "Saisie incomplète ou invalide", texte);
    }

    public static boolean confirmer(String texte) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, texte, ButtonType.YES, ButtonType.NO);
        a.setHeaderText(null);
        return a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    /** Distingue les erreurs : REST (code HTTP), SOAP Fault, service injoignable, autre. */
    public static void erreur(Throwable t) {
        String titre;
        if (t instanceof ApiClientException e) {
            titre = e.getStatus() == 0 ? "Service injoignable" : "Erreur du service REST (HTTP " + e.getStatus() + ")";
        } else if (t.getClass().getSimpleName().startsWith("FactureInvalide")) {
            titre = "Refusé par le service SOAP (SOAP Fault)";
        } else if (t instanceof jakarta.xml.ws.WebServiceException) {
            titre = "Erreur du service SOAP (le serveur ServeurJWS est-il démarré ?)";
        } else {
            titre = "Erreur";
        }
        etat("Erreur : " + titre);
        afficher(Alert.AlertType.ERROR, titre, String.valueOf(t.getMessage()));
    }

    public static void texte(String titre, String contenu) {
        TextArea zone = new TextArea(contenu);
        zone.setEditable(false);
        zone.setWrapText(true);
        zone.setPrefSize(640, 360);
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(titre);
        a.setHeaderText(titre);
        a.getDialogPane().setContent(zone);
        a.setResizable(true);
        a.showAndWait();
    }

    private static void afficher(Alert.AlertType type, String titre, String texte) {
        Alert a = new Alert(type);
        a.setTitle(titre);
        a.setHeaderText(titre);
        a.setContentText(texte);
        a.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        a.showAndWait();
    }
}
