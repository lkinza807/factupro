package factupro.metier;

import factupro.model.Facture;
import factupro.model.LigneFacture;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Validation métier d'une facture (cohérence des données avant calcul / persistance / export XML). */
public final class FactureValidateur {

    private FactureValidateur() {}

    public static List<String> valider(Facture f) {
        List<String> e = new ArrayList<>();
        if (f == null) { e.add("Facture absente"); return e; }

        if (f.getDateEmission() == null) e.add("dateEmission : obligatoire");
        if (f.getDateEcheance() == null) e.add("dateEcheance : obligatoire");
        if (f.getDateEmission() != null && f.getDateEcheance() != null
                && f.getDateEcheance().isBefore(f.getDateEmission()))
            e.add("dateEcheance : doit être postérieure ou égale à dateEmission");

        if (f.getDevise() == null || !f.getDevise().matches("[A-Z]{3}"))
            e.add("devise : code ISO sur 3 lettres majuscules (ex. TND)");

        if (f.getClient() == null) e.add("client : obligatoire");
        else for (String err : ClientValidateur.valider(f.getClient())) e.add("client." + err);

        if (f.getLignes() == null || f.getLignes().isEmpty()) {
            e.add("lignes : au moins une ligne est requise");
        } else {
            int i = 1;
            for (LigneFacture l : f.getLignes()) {
                String p = "ligne " + i++ + " : ";
                if (l.getDescription() == null || l.getDescription().trim().length() < 2)
                    e.add(p + "description obligatoire (2 caractères minimum)");
                if (l.getQuantite() == null || l.getQuantite().signum() <= 0)
                    e.add(p + "quantité doit être strictement positive");
                else if (l.getQuantite().stripTrailingZeros().scale() > 3)
                    e.add(p + "quantité : 3 décimales maximum");
                if (l.getPrixUnitaireHT() == null || l.getPrixUnitaireHT().signum() < 0)
                    e.add(p + "prix unitaire HT doit être positif ou nul");
                else if (l.getPrixUnitaireHT().stripTrailingZeros().scale() > 3)
                    e.add(p + "prix unitaire : 3 décimales maximum");
                if (l.getTauxTva() == null || !tauxAutorise(l.getTauxTva()))
                    e.add(p + "taux de TVA autorisés : " + Constantes.TAUX_TVA);
            }
        }
        return e;
    }

    private static boolean tauxAutorise(BigDecimal taux) {
        for (int autorise : Constantes.TAUX_TVA)
            if (taux.compareTo(BigDecimal.valueOf(autorise)) == 0) return true;
        return false;
    }
}
