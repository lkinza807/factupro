package factupro.model;

import jakarta.xml.bind.annotation.XmlEnum;

/** Cycle de vie d'une facture : BROUILLON -> EMISE -> PAYEE (ou ANNULEE). */
@XmlEnum
public enum Statut {
    BROUILLON, EMISE, PAYEE, ANNULEE;

    /** Transitions autorisées (règle métier de cohérence). */
    public boolean peutPasserA(Statut cible) {
        switch (this) {
            case BROUILLON: return cible == EMISE || cible == ANNULEE;
            case EMISE:     return cible == PAYEE || cible == ANNULEE;
            default:        return false;      // PAYEE et ANNULEE sont définitifs
        }
    }
}
