package factupro.client;

import factupro.client.api.RestClient;
import factupro.client.api.SoapClient;
import factupro.client.ui.ClientsPane;
import factupro.client.ui.Dialogs;
import factupro.client.ui.FacturesPane;
import factupro.client.ui.XmlPane;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

/**
 * Interface graphique FactuPro (B3) : remplace la console.
 * Gestion quotidienne -> service REST (JSON) ; échange normalisé avec les partenaires -> service SOAP (XML).
 */
public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        RestClient rest = new RestClient(System.getProperty("factupro.rest.url",
                "http://localhost:8080/factupro-rest/api"));
        SoapClient soap = new SoapClient();

        Label etat = new Label("Prêt - REST : " + rest.getBase());
        etat.setPadding(new Insets(4, 10, 4, 10));
        Dialogs.lierBarreEtat(etat);

        TabPane onglets = new TabPane(
                onglet("Clients", new ClientsPane(rest)),
                onglet("Factures", new FacturesPane(rest, soap)),
                onglet("Échange XML (SOAP)", new XmlPane(soap)));

        BorderPane racine = new BorderPane(onglets);
        racine.setBottom(etat);
        stage.setTitle("FactuPro - Facturation électronique pour PME");
        stage.setScene(new Scene(racine, 1000, 620));
        stage.show();
    }

    private static Tab onglet(String titre, javafx.scene.Node contenu) {
        Tab t = new Tab(titre, contenu);
        t.setClosable(false);
        return t;
    }
}
