package factupro.metier;

import factupro.model.Client;
import factupro.model.Facture;
import factupro.model.LigneFacture;
import factupro.model.Statut;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FactureMetierTest {

    /** Reproduit la facture FAC-2026-0003 de xml/facture.xml (totaux connus). */
    private Facture exemple() {
        Facture f = new Facture();
        f.setNumero("FAC-2026-0003");
        f.setStatut(Statut.EMISE);
        f.setDateEmission(LocalDate.of(2026, 10, 5));
        f.setDateEcheance(LocalDate.of(2026, 11, 4));
        f.setClient(new Client("Pharmacie Ennour", "2468135C", "pharmacie.ennour@mail.tn", "Sfax"));
        f.getLignes().add(new LigneFacture("Formation Excel (journée)", new BigDecimal("2"), new BigDecimal("350.000"), new BigDecimal("19")));
        f.getLignes().add(new LigneFacture("Manuel de formation", new BigDecimal("5"), new BigDecimal("25.000"), new BigDecimal("7")));
        return f;
    }

    @Test
    void calculDesTotaux() {
        Facture f = exemple();
        FactureCalculateur.calculerTotaux(f);
        assertEquals(new BigDecimal("825.000"), f.getTotalHT());
        assertEquals(new BigDecimal("141.750"), f.getTotalTva());
        assertEquals(new BigDecimal("1.000"), f.getTimbreFiscal());
        assertEquals(new BigDecimal("967.750"), f.getTotalTTC());
    }

    @Test
    void validationDetecteLesErreurs() {
        Facture f = exemple();
        f.getLignes().get(0).setTauxTva(new BigDecimal("20"));
        f.getLignes().get(1).setQuantite(new BigDecimal("-1"));
        f.setDateEcheance(LocalDate.of(2026, 9, 1));
        List<String> erreurs = FactureValidateur.valider(f);
        assertEquals(3, erreurs.size(), erreurs.toString());
    }

    @Test
    void factureValideSansErreur() {
        assertTrue(FactureValidateur.valider(exemple()).isEmpty());
    }

    @Test
    void xmlGenereEstConformeAuXsd() {
        Facture f = exemple();
        FactureCalculateur.calculerTotaux(f);
        String xml = FactureXml.versXml(f);
        assertTrue(FactureXml.valider(xml).isEmpty(), FactureXml.valider(xml).toString());
    }

    @Test
    void allerRetourJaxb() {
        Facture f = exemple();
        FactureCalculateur.calculerTotaux(f);
        Facture relue = FactureXml.depuisXml(FactureXml.versXml(f));
        assertEquals("FAC-2026-0003", relue.getNumero());
        assertEquals(LocalDate.of(2026, 10, 5), relue.getDateEmission());
        assertEquals(2, relue.getLignes().size());
        assertEquals(0, new BigDecimal("967.750").compareTo(relue.getTotalTTC()));
    }

    @Test
    void xmlInvalideEstRefuse() {
        assertFalse(FactureXml.valider("<facture>pas du tout conforme</facture>").isEmpty());
        assertThrows(XmlInvalideException.class, () -> FactureXml.depuisXml("<a><b></a>"));
    }
}
