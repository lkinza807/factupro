package factupro.client.ui;

import factupro.metier.FactureCalculateur;
import factupro.metier.FactureValidateur;
import factupro.model.Client;
import factupro.model.Facture;
import factupro.model.LigneFacture;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Fenêtre de saisie / modification d'une facture (client, dates, lignes). Totaux prévisualisés localement. */
public class FactureDialog extends Dialog<Facture> {

    private final ComboBox<Client> clientBox = new ComboBox<>();
    private final DatePicker emission = new DatePicker(LocalDate.now());
    private final DatePicker echeance = new DatePicker(LocalDate.now().plusDays(30));
    private final ObservableList<LigneFacture> lignes = FXCollections.observableArrayList();
    private final TableView<LigneFacture> tableLignes = new TableView<>(lignes);
    private final Label totaux = new Label();
    private final Facture source;

    public FactureDialog(List<Client> clients, Facture existante) {
        this.source = existante;
        setTitle(existante == null ? "Nouvelle facture" : "Modifier la facture " + existante.getNumero());
        setHeaderText(existante == null ? "Le numéro et les totaux seront attribués par le serveur."
                                        : "Seule une facture BROUILLON est modifiable.");

        clientBox.setItems(FXCollections.observableArrayList(clients));
        clientBox.setPrefWidth(300);

        // ---- tableau des lignes
        tableLignes.getColumns().add(col("Description", l -> l.getDescription(), 230));
        tableLignes.getColumns().add(col("Qté", l -> l.getQuantite().stripTrailingZeros().toPlainString(), 60));
        tableLignes.getColumns().add(col("PU HT", l -> l.getPrixUnitaireHT().toPlainString(), 90));
        tableLignes.getColumns().add(col("TVA %", l -> l.getTauxTva().stripTrailingZeros().toPlainString(), 60));
        tableLignes.getColumns().add(col("Montant HT", l -> FactureCalculateur.montantHT(l).toPlainString(), 100));
        tableLignes.setPrefHeight(170);

        // ---- saisie d'une ligne
        TextField desc = new TextField();
        desc.setPromptText("Description");
        TextField qte = new TextField("1");
        qte.setPrefWidth(60);
        TextField pu = new TextField();
        pu.setPromptText("PU HT");
        pu.setPrefWidth(90);
        ComboBox<Integer> tva = new ComboBox<>(FXCollections.observableArrayList(0, 7, 13, 19));
        tva.setValue(19);
        Button ajouter = new Button("Ajouter la ligne");
        ajouter.setOnAction(e -> {
            try {
                LigneFacture l = new LigneFacture(desc.getText().trim(), nombre(qte.getText()),
                        nombre(pu.getText()), BigDecimal.valueOf(tva.getValue()));
                lignes.add(l);
                desc.clear(); qte.setText("1"); pu.clear();
                majTotaux();
            } catch (NumberFormatException ex) {
                Dialogs.avertir("Quantité et prix doivent être des nombres (ex. 2 ou 150.500).");
            }
        });
        Button retirer = new Button("Retirer la ligne");
        retirer.setOnAction(e -> {
            LigneFacture l = tableLignes.getSelectionModel().getSelectedItem();
            if (l != null) { lignes.remove(l); majTotaux(); }
        });
        HBox saisie = new HBox(6, desc, qte, pu, tva, ajouter, retirer);
        HBox.setHgrow(desc, Priority.ALWAYS);

        GridPane haut = new GridPane();
        haut.setHgap(10);
        haut.setVgap(8);
        haut.addRow(0, new Label("Client *"), clientBox);
        haut.addRow(1, new Label("Date d'émission *"), emission);
        haut.addRow(2, new Label("Date d'échéance *"), echeance);

        VBox contenu = new VBox(10, haut, new Label("Lignes de facture"), tableLignes, saisie, totaux);
        contenu.setPadding(new Insets(10));
        contenu.setPrefWidth(720);
        getDialogPane().setContent(contenu);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        if (existante != null) {
            clients.stream().filter(c -> c.getId().equals(existante.getClient().getId())).findFirst().ifPresent(clientBox::setValue);
            emission.setValue(existante.getDateEmission());
            echeance.setValue(existante.getDateEcheance());
            lignes.addAll(existante.getLignes());
        }
        majTotaux();

        // Contrôle local avant fermeture (mêmes règles métier que le serveur : module factupro-core)
        Button ok = (Button) getDialogPane().lookupButton(ButtonType.OK);
        ok.addEventFilter(ActionEvent.ACTION, ev -> {
            List<String> erreurs = FactureValidateur.valider(construire());
            if (!erreurs.isEmpty()) {
                Dialogs.avertir(String.join("\n", erreurs));
                ev.consume();                                     // la fenêtre reste ouverte
            }
        });
        setResultConverter(bouton -> bouton == ButtonType.OK ? construire() : null);
    }

    private Facture construire() {
        Facture f = new Facture();
        if (source != null) { f.setId(source.getId()); f.setNumero(source.getNumero()); f.setStatut(source.getStatut()); }
        f.setClient(clientBox.getValue());
        f.setDateEmission(emission.getValue());
        f.setDateEcheance(echeance.getValue());
        f.setDevise("TND");
        f.getLignes().addAll(lignes);
        FactureCalculateur.calculerTotaux(f);
        return f;
    }

    private void majTotaux() {
        Facture f = new Facture();
        f.getLignes().addAll(lignes);
        FactureCalculateur.calculerTotaux(f);
        totaux.setText("Aperçu :  HT " + f.getTotalHT() + "   |   TVA " + f.getTotalTva()
                + "   |   Timbre " + f.getTimbreFiscal() + "   |   TTC " + f.getTotalTTC() + " TND");
    }

    private static BigDecimal nombre(String s) {
        return new BigDecimal(s.trim().replace(',', '.'));
    }

    private static TableColumn<LigneFacture, String> col(String titre, java.util.function.Function<LigneFacture, String> f, double w) {
        TableColumn<LigneFacture, String> c = new TableColumn<>(titre);
        c.setCellValueFactory(cd -> new SimpleStringProperty(f.apply(cd.getValue())));
        c.setPrefWidth(w);
        return c;
    }
}
