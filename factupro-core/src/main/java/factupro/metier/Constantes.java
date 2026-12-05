package factupro.metier;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/** Règles et constantes métier (fiscalité tunisienne, simplifiée). */
public final class Constantes {

    private Constantes() {}

    /** Droit de timbre appliqué à chaque facture (1 dinar). */
    public static final BigDecimal TIMBRE_FISCAL = new BigDecimal("1.000");

    /** Taux de TVA autorisés : exonéré, 7 %, 13 %, 19 %. */
    public static final List<Integer> TAUX_TVA = List.of(0, 7, 13, 19);

    /** Les montants sont exprimés en dinars avec 3 décimales (millimes). */
    public static final int ECHELLE = 3;
    public static final RoundingMode ARRONDI = RoundingMode.HALF_UP;

    /** Mêmes motifs que dans xml/facture.xsd : une seule règle, deux contrôles. */
    public static final String REGEX_MATRICULE = "[0-9]{7}[A-Z](/[ABDNP]/[MPCNE]/[0-9]{3})?";
    public static final String REGEX_EMAIL = "[^@\\s]+@[^@\\s]+\\.[^@\\s]+";
    public static final String REGEX_NUMERO = "FAC-[0-9]{4}-[0-9]{4}";
}
