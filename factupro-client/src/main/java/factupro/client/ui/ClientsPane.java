package factupro.client.ui;

import factupro.client.api.RestClient;
import factupro.metier.ClientValidateur;
import factupro.model.Client;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

/** Onglet « Clients » : CRUD complet via le service REST (/api/clients). */
public class ClientsPane extends BorderPane {

    private final RestClient rest;
    private final TableView<Client> table = new TableView<>();
    private final TextField recherche = new TextField();
    private final TextField nom = new TextField();
    private final TextField matricule = new TextField();
    private final TextField email = new TextField();
    private final TextField adresse = new TextField();
    private Long idSelectionne;

    public ClientsPane(RestClient rest) {
        this.rest = rest;

        table.getColumns().add(colonne("ID", c -> String.valueOf(c.getId()), 50));
        table.getColumns().add(colonne("Nom", Client::getNom, 190));
        table.getColumns().add(colonne("Matricule fiscal", Client::getMatriculeFiscal, 140));
        table.getColumns().add(colonne("E-mail", Client::getEmail, 190));
        table.getColumns().add(colonne("Adresse", Client::getAdresse, 220));
        table.getSelectionModel().selectedItemProperty().addListener((obs, ancien, c) -> remplirFormulaire(c));

        recherche.setPromptText("Rechercher (nom ou matricule)…");
        recherche.setOnAction(e -> actualiser());
        Button btnRech = new Button("Rechercher");
        btnRech.setOnAction(e -> actualiser());
        Button btnActu = new Button("Actualiser");
        btnActu.setOnAction(e -> { recherche.clear(); actualiser(); });
        HBox haut = new HBox(8, recherche, btnRech, btnActu);
        haut.setPadding(new Insets(10));
        HBox.setHgrow(recherche, Priority.ALWAYS);

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        form.setPadding(new Insets(10));
        form.addRow(0, new Label("Nom *"), nom);
        form.addRow(1, new Label("Matricule fiscal *"), matricule);
        form.addRow(2, new Label("E-mail"), email);
        form.addRow(3, new Label("Adresse"), adresse);
        matricule.setPromptText("1234567A ou 1234567A/B/M/000");
        nom.setPrefWidth(260);

        Button nouveau = new Button("Nouveau");
        nouveau.setOnAction(e -> { table.getSelectionModel().clearSelection(); remplirFormulaire(null); });
        Button enregistrer = new Button("Enregistrer");
        enregistrer.setDefaultButton(true);
        enregistrer.setOnAction(e -> enregistrer());
        Button supprimer = new Button("Supprimer");
        supprimer.setOnAction(e -> supprimer());
        HBox boutons = new HBox(8, nouveau, enregistrer, supprimer);
        boutons.setPadding(new Insets(0, 10, 10, 10));

        VBox droite = new VBox(new Label("  Fiche client"), form, boutons);
        droite.setPrefWidth(380);

        setTop(haut);
        setCenter(table);
        setRight(droite);
        actualiser();
    }

    private static <T> TableColumn<T, String> colonne(String titre, java.util.function.Function<T, String> f, double largeur) {
        TableColumn<T, String> col = new TableColumn<>(titre);
        col.setCellValueFactory(cd -> new SimpleStringProperty(f.apply(cd.getValue())));
        col.setPrefWidth(largeur);
        return col;
    }

    private void remplirFormulaire(Client c) {
        idSelectionne = (c == null) ? null : c.getId();
        nom.setText(c == null ? "" : nz(c.getNom()));
        matricule.setText(c == null ? "" : nz(c.getMatriculeFiscal()));
        email.setText(c == null ? "" : nz(c.getEmail()));
        adresse.setText(c == null ? "" : nz(c.getAdresse()));
    }

    private static String nz(String s) { return s == null ? "" : s; }

    public void actualiser() {
        Async.run(() -> rest.clients(recherche.getText()), liste -> {
            table.setItems(FXCollections.observableArrayList(liste));
            Dialogs.etat(liste.size() + " client(s) chargé(s) depuis le service REST");
        });
    }

    private void enregistrer() {
        Client c = new Client(nom.getText().trim(), matricule.getText().trim().toUpperCase(),
                email.getText().trim(), adresse.getText().trim());
        List<String> erreurs = ClientValidateur.valider(c);          // contrôle local (même règle que le serveur)
        if (!erreurs.isEmpty()) { Dialogs.avertir(String.join("\n", erreurs)); return; }
        if (idSelectionne == null) {
            Async.run(() -> rest.creerClient(c), cree -> {            // POST -> 201
                Dialogs.etat("Client créé (id=" + cree.getId() + ")");
                actualiser();
            });
        } else {
            c.setId(idSelectionne);
            Async.run(() -> rest.modifierClient(c), maj -> {          // PUT -> 200
                Dialogs.etat("Client modifié (id=" + maj.getId() + ")");
                actualiser();
            });
        }
    }

    private void supprimer() {
        Client c = table.getSelectionModel().getSelectedItem();
        if (c == null) { Dialogs.avertir("Sélectionnez un client dans la liste."); return; }
        if (!Dialogs.confirmer("Supprimer le client « " + c.getNom() + " » ?")) return;
        Async.run(() -> { rest.supprimerClient(c.getId()); return Boolean.TRUE; }, ok -> {   // DELETE -> 204 ou 409
            Dialogs.etat("Client supprimé");
            remplirFormulaire(null);
            actualiser();
        });
    }
}
