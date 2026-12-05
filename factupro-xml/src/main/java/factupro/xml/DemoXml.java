package factupro.xml;

import org.w3c.dom.Document;

import javax.xml.validation.Schema;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Démonstration A1 : XML bien formé -> validation XSD -> requêtes XPath -> XSLT.
 * Lancement : mvn -q compile exec:java   (dans factupro-xml)
 */
public class DemoXml {

    public static void main(String[] args) throws Exception {
        Schema schema = ValidationXsd.chargerSchema("facture.xsd");

        titre("1. Document bien formé et valide : facture.xml");
        try (InputStream in = ressource("facture.xml")) {
            ValidationXsd.parser(in);
            System.out.println("  Bien formé : oui");
        }
        try (InputStream in = ressource("facture.xml")) {
            List<String> erreurs = ValidationXsd.valider(schema, in);
            System.out.println(erreurs.isEmpty() ? "  Valide selon facture.xsd : oui"
                                                 : "  Erreurs : " + erreurs);
        }

        titre("2. Document volontairement invalide : facture-invalide.xml");
        try (InputStream in = ressource("facture-invalide.xml")) {
            List<String> erreurs = ValidationXsd.valider(schema, in);
            System.out.println("  " + erreurs.size() + " erreur(s) détectée(s) par le XSD :");
            erreurs.forEach(e -> System.out.println("   - " + e));
        }

        titre("3. Document mal formé (balise non fermée)");
        ValidationXsd.demoMalForme();

        titre("4. Requêtes XPath sur facture.xml");
        Document doc;
        try (InputStream in = ressource("facture.xml")) {
            doc = ValidationXsd.parser(in);
        }
        for (Map.Entry<String, String> q : RequetesXPath.REQUETES.entrySet()) {
            System.out.println("  " + q.getKey());
            System.out.println("    XPath    : " + q.getValue());
            System.out.println("    Résultat : " + RequetesXPath.evaluer(doc, q.getValue()));
        }

        titre("5. Transformation XSLT -> HTML");
        Path sortie = Path.of("target", "factures.html");
        Files.createDirectories(sortie.getParent());
        try (InputStream xml = ressource("facture.xml");
             InputStream xsl = ressource("facture.xsl");
             OutputStream out = Files.newOutputStream(sortie)) {
            TransformationXslt.transformer(xml, xsl, out);
        }
        System.out.println("  Page générée : " + sortie.toAbsolutePath());
    }

    private static InputStream ressource(String nom) {
        InputStream in = DemoXml.class.getResourceAsStream("/" + nom);
        if (in == null) throw new IllegalStateException("Ressource introuvable : " + nom);
        return in;
    }

    private static void titre(String t) {
        System.out.println("\n=== " + t + " ===");
    }
}
