package factupro.metier;

import factupro.model.Facture;
import factupro.model.LigneFacture;

import java.math.BigDecimal;

/**
 * Couche MÉTIER : calcul des montants. Aucune dépendance à JPA, SOAP ou REST :
 * la même logique sert le service SOAP, le service REST et l'interface JavaFX.
 */
public final class FactureCalculateur {

    private FactureCalculateur() {}

    private static BigDecimal nz(BigDecimal v) { return v == null ? BigDecimal.ZERO : v; }

    public static BigDecimal montantHT(LigneFacture l) {
        return nz(l.getQuantite()).multiply(nz(l.getPrixUnitaireHT()))
                .setScale(Constantes.ECHELLE, Constantes.ARRONDI);
    }

    public static BigDecimal montantTva(LigneFacture l) {
        return montantHT(l).multiply(nz(l.getTauxTva()))
                .divide(BigDecimal.valueOf(100), Constantes.ECHELLE, Constantes.ARRONDI);
    }

    /** Recalcule totalHT, totalTva, timbreFiscal et totalTTC à partir des lignes. */
    public static void calculerTotaux(Facture f) {
        BigDecimal ht = BigDecimal.ZERO.setScale(Constantes.ECHELLE);
        BigDecimal tva = BigDecimal.ZERO.setScale(Constantes.ECHELLE);
        if (f.getLignes() != null) {
            for (LigneFacture l : f.getLignes()) {
                ht = ht.add(montantHT(l));
                tva = tva.add(montantTva(l));
            }
        }
        f.setTotalHT(ht);
        f.setTotalTva(tva);
        f.setTimbreFiscal(Constantes.TIMBRE_FISCAL);
        f.setTotalTTC(ht.add(tva).add(Constantes.TIMBRE_FISCAL));
    }
}
