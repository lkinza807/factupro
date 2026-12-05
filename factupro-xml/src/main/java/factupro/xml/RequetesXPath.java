package factupro.xml;

import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.namespace.NamespaceContext;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * A1 - Interrogation du document avec XPath 1.0 (JAXP).
 * Le document utilise un espace de noms : le préfixe « f » doit être déclaré
 * via un NamespaceContext, sinon aucune requête ne retourne de résultat.
 */
public final class RequetesXPath {

    public static final String NS = "http://factupro.sfax.tn/facture";

    /** Requêtes de démonstration : libellé -> expression XPath. */
    public static final Map<String, String> REQUETES = new LinkedHashMap<>();
    static {
        REQUETES.put("Nombre de factures",
                "count(//f:facture)");
        REQUETES.put("Numéros des factures émises (statut EMISE)",
                "//f:facture[@statut='EMISE']/@numero");
        REQUETES.put("Factures dont le total TTC dépasse 1000 TND",
                "//f:facture[f:totalTTC > 1000]/@numero");
        REQUETES.put("Total TTC encaissé (factures PAYEE)",
                "sum(//f:facture[@statut='PAYEE']/f:totalTTC)");
        // La date du jour est calculée à l'exécution (et non codée en dur) : le résultat reste juste dans le temps.
        LocalDate aujourdhui = LocalDate.now();
        REQUETES.put("Factures EMISES en retard au " + aujourdhui + " (échéance dépassée)",
                "//f:facture[@statut='EMISE'][number(translate(f:dateEcheance,'-','')) < "
                        + aujourdhui.format(DateTimeFormatter.BASIC_ISO_DATE) + "]/@numero");
        REQUETES.put("Factures du client « Atelier Sfax Meuble »",
                "//f:facture[f:client/f:nom='Atelier Sfax Meuble']/@numero");
        REQUETES.put("Clients dont le nom contient « Tech »",
                "//f:facture[contains(f:client/f:nom,'Tech')]/f:client/f:nom");
        REQUETES.put("Description des lignes soumises à 7 % de TVA",
                "//f:ligne[f:tauxTva=7]/f:description");
        REQUETES.put("Factures comportant plus d'une ligne",
                "//f:facture[count(f:lignes/f:ligne) > 1]/@numero");
        REQUETES.put("Dernière facture du document",
                "(//f:facture)[last()]/@numero");
        REQUETES.put("Total TTC de la facture FAC-2026-0003",
                "//f:facture[@numero='FAC-2026-0003']/f:totalTTC/text()");
    }

    private RequetesXPath() {}

    private static XPath nouveauXPath() {
        XPath xpath = XPathFactory.newInstance().newXPath();
        xpath.setNamespaceContext(new NamespaceContext() {
            public String getNamespaceURI(String prefix) { return "f".equals(prefix) ? NS : null; }
            public String getPrefix(String uri) { return NS.equals(uri) ? "f" : null; }
            public Iterator<String> getPrefixes(String uri) { return List.of("f").iterator(); }
        });
        return xpath;
    }

    /** Exécute une expression : renvoie un texte (nombre/valeur) ou la liste des nœuds trouvés. */
    public static String evaluer(Document doc, String expression) throws Exception {
        XPath xpath = nouveauXPath();
        boolean scalaire = expression.startsWith("count(") || expression.startsWith("sum(");
        if (scalaire) {
            Double d = (Double) xpath.evaluate(expression, doc, XPathConstants.NUMBER);
            return (d == Math.rint(d)) ? String.valueOf(d.longValue()) : String.format(Locale.ROOT, "%.3f", d);
        }
        NodeList nodes = (NodeList) xpath.evaluate(expression, doc, XPathConstants.NODESET);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < nodes.getLength(); i++) {
            Node n = nodes.item(i);
            if (i > 0) sb.append(", ");
            sb.append(n.getTextContent().trim());
        }
        return nodes.getLength() == 0 ? "(aucun résultat)" : sb.toString();
    }
}
