package factupro.client.ui;

import factupro.client.api.RestClient;
import factupro.client.api.SoapClient;
import factupro.model.Facture;
import factupro.model.Statut;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.function.Function;

/**
 * Onglet « Factures » : CRUD + cycle de vie via REST ; export XML et calcul de totaux via SOAP.
 */
public class FacturesPane extends BorderPane {

    private final RestClient rest;
    private final SoapClient soap;
    private final TableView<Facture> table = new TableView<>();
    private final ComboBox<String> filtre = new ComboBox<>();

    public FacturesPane(RestClient rest, SoapClient soap) {
        this.rest = rest;
        this.soap = soap;

        table.getColumns().add(col("Numéro", Facture::getNumero, 120));
        table.getColumns().add(col("Client", f -> f.getClient().getNom(), 200));
        table.getColumns().add(col("Émission", f -> String.valueOf(f.getDateEmission()), 95));
        table.getColumns().add(col("Échéance", f -> String.valueOf(f.getDateEcheance()), 95));
        table.getColumns().add(col("Total TTC", f -> f.getTotalTTC().toPlainString() + " " + f.getDevise(), 130));
        table.getColumns().add(col("Statut", f -> f.getStatut().name(), 100));
        table.getColumns().add(col("Alerte", f -> enRetard(f) ? "En retard" : "", 90));

        filtre.getItems().add("Tous les statuts");
        for (Statut s : Statut.values()) filtre.getItems().add(s.name());
        filtre.getSelectionModel().selectFirst();
        filtre.setOnAction(e -> actualiser());

        Button actu = bouton("Actualiser", this::actualiser);
        HBox haut = new HBox(8, new Label("Filtrer :"), filtre, actu);
        haut.setPadding(new Insets(10));

        HBox crud = new HBox(8,
                bouton("Nouvelle", this::nouvelle),
                bouton("Modifier", this::modifier),
                bouton("Supprimer", this::supprimer));
        HBox cycle = new HBox(8,
                bouton("Émettre", () -> statut("EMISE")),
                bouton("Marquer payée", () -> statut("PAYEE")),
                bouton("Annuler", () -> statut("ANNULEE")));
        HBox soapBar = new HBox(8,
                bouton("Calculer les totaux (SOAP)", this::totauxSoap),
                bouton("Exporter en XML (SOAP)", this::exporterXml));
        VBox bas = new VBox(6, new Label("Gestion (REST) :"), new HBox(20, crud, cycle),
                new Label("Échange normalisé (SOAP) :"), soapBar);
        bas.setPadding(new Insets(10));

        setTop(haut);
        setCenter(table);
        setBottom(bas);
        actualiser();
    }

    private static boolean enRetard(Facture f) {
        return f.getStatut() == Statut.EMISE && f.getDateEcheance().isBefore(LocalDate.now());
    }

    private static Button bouton(String texte, Runnable action) {
        Button b = new Button(texte);
        b.setOnAction(e -> action.run());
        return b;
    }

    private static TableColumn<Facture, String> col(String titre, Function<Facture, String> f, double w) {
        TableColumn<Facture, String> c = new TableColumn<>(titre);
        c.setCellValueFactory(cd -> new SimpleStringProperty(f.apply(cd.getValue())));
        c.setPrefWidth(w);
        return c;
    }

    private Facture selection() {
        Facture f = table.getSelectionModel().getSelectedItem();
        if (f == null) Dialogs.avertir("Sélectionnez une facture dans la liste.");
        return f;
    }

    public void actualiser() {
        String s = filtre.getValue();
        String statutFiltre = (s == null || s.startsWith("Tous")) ? null : s;
        Async.run(() -> rest.factures(statutFiltre), liste -> {
            table.setItems(FXCollections.observableArrayList(liste));
            Dialogs.etat(liste.size() + " facture(s) chargée(s) depuis le service REST");
        });
    }

    // ------------------------------------------------------------------ REST
    private void nouvelle() {
        Async.run(() -> rest.clients(null), clients -> {
            if (clients.isEmpty()) { Dialogs.avertir("Créez d'abord un client (onglet Clients)."); return; }
            new FactureDialog(clients, null).showAndWait().ifPresent(f ->
                    Async.run(() -> rest.creerFacture(f), cree -> {          // POST -> 201 Created
                        Dialogs.etat("Facture " + cree.getNumero() + " créée");
                        actualiser();
                    }));
        });
    }

    private void modifier() {
        Facture choisie = selection();
        if (choisie == null) return;
        Async.run(() -> rest.clients(null), clients ->
                new FactureDialog(clients, choisie).showAndWait().ifPresent(f ->
                        Async.run(() -> rest.modifierFacture(f), maj -> {    // PUT -> 200 ou 409
                            Dialogs.etat("Facture " + maj.getNumero() + " modifiée");
                            actualiser();
                        })));
    }

    private void supprimer() {
        Facture f = selection();
        if (f == null || !Dialogs.confirmer("Supprimer la facture " + f.getNumero() + " ?")) return;
        Async.run(() -> { rest.supprimerFacture(f.getId()); return Boolean.TRUE; }, ok -> {   // DELETE -> 204 ou 409
            Dialogs.etat("Facture " + f.getNumero() + " supprimée");
            actualiser();
        });
    }

    private void statut(String cible) {
        Facture f = selection();
        if (f == null) return;
        Async.run(() -> rest.changerStatut(f.getId(), cible), maj -> {       // PUT /{id}/statut
            Dialogs.etat("Facture " + maj.getNumero() + " : statut " + maj.getStatut());
            actualiser();
        });
    }

    // ------------------------------------------------------------------ SOAP
    private void totauxSoap() {
        Facture f = selection();
        if (f == null) return;
        Async.run(() -> soap.calculerTotaux(f), texte -> Dialogs.info("Totaux calculés par le service SOAP", texte));
    }

    private void exporterXml() {
        Facture f = selection();
        if (f == null) return;
        Async.run(() -> soap.genererXml(f), xml -> {
            Dialogs.texte("XML normalisé de " + f.getNumero() + " (généré par le service SOAP)", xml);
            FileChooser fc = new FileChooser();
            fc.setTitle("Enregistrer le XML");
            fc.setInitialFileName(f.getNumero() + ".xml");
            File cible = fc.showSaveDialog(getScene().getWindow());
            if (cible != null) {
                try {
                    Files.writeString(cible.toPath(), xml, StandardCharsets.UTF_8);
                    Dialogs.etat("XML enregistré : " + cible.getAbsolutePath());
                } catch (Exception e) {
                    Dialogs.erreur(e);
                }
            }
        });
    }
}
