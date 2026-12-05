package factupro.client.ui;

import factupro.client.api.SoapClient;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Onglet « Échange XML (SOAP) » : simule la réception d'une facture envoyée par un partenaire.
 * Ouvrez xml/facture-invalide.xml pour voir le rapport d'erreurs ou le SOAP Fault.
 */
public class XmlPane extends BorderPane {

    private final SoapClient soap;
    private final TextArea xml = new TextArea();
    private final TextArea resultat = new TextArea();

    public XmlPane(SoapClient soap) {
        this.soap = soap;
        xml.setFont(Font.font("Monospaced", 12));
        xml.setPromptText("Collez ici un document XML de facture ou ouvrez un fichier…");
        resultat.setEditable(false);
        resultat.setFont(Font.font("Monospaced", 12));
        resultat.setPrefRowCount(8);

        Button ouvrir = new Button("Ouvrir un fichier XML…");
        ouvrir.setOnAction(e -> ouvrir());
        Button valider = new Button("Valider (SOAP validerXml)");
        valider.setOnAction(e -> {
            String doc = xml.getText();
            Async.run(() -> soap.validerXml(doc), resultat::setText);
        });
        Button importer = new Button("Importer (SOAP importerXml)");
        importer.setOnAction(e -> {
            String doc = xml.getText();
            Async.run(() -> soap.importerXml(doc), resultat::setText);   // SOAP Fault -> fenêtre d'erreur
        });
        HBox barre = new HBox(8, ouvrir, valider, importer);
        barre.setPadding(new Insets(10));

        VBox bas = new VBox(4, new Label("Résultat du service :"), resultat);
        bas.setPadding(new Insets(10));
        setTop(barre);
        setCenter(xml);
        setBottom(bas);
    }

    private void ouvrir() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Ouvrir un document XML");
        File dossierXml = new File("xml");
        if (!dossierXml.isDirectory()) dossierXml = new File("../xml");
        if (dossierXml.isDirectory()) fc.setInitialDirectory(dossierXml);
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("XML", "*.xml"));
        File f = fc.showOpenDialog(getScene().getWindow());
        if (f == null) return;
        try {
            xml.setText(Files.readString(f.toPath(), StandardCharsets.UTF_8));
            Dialogs.etat("Fichier chargé : " + f.getName());
        } catch (Exception e) {
            Dialogs.erreur(e);
        }
    }
}
