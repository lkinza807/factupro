package factupro.metier;

import factupro.model.Client;

import java.util.ArrayList;
import java.util.List;

/** Validation des entrées d'un client. Retourne la liste des erreurs (vide = valide). */
public final class ClientValidateur {

    private ClientValidateur() {}

    public static List<String> valider(Client c) {
        List<String> e = new ArrayList<>();
        if (c == null) { e.add("Client absent"); return e; }
        if (c.getNom() == null || c.getNom().trim().length() < 2 || c.getNom().length() > 100)
            e.add("nom : obligatoire (2 à 100 caractères)");
        if (c.getMatriculeFiscal() == null || !c.getMatriculeFiscal().matches(Constantes.REGEX_MATRICULE))
            e.add("matriculeFiscal : format attendu 1234567A (ou 1234567A/B/M/000)");
        if (c.getEmail() != null && !c.getEmail().isBlank() && !c.getEmail().matches(Constantes.REGEX_EMAIL))
            e.add("email : adresse invalide");
        if (c.getAdresse() != null && c.getAdresse().length() > 255)
            e.add("adresse : 255 caractères maximum");
        return e;
    }
}
