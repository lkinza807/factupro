package factupro.xml;

import org.w3c.dom.Document;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * A1 - Bien-formation (parser XML) puis validité (XSD) avec JAXP.
 * Deux niveaux de contrôle, comme dans le cours : un document peut être
 * bien formé sans être valide.
 */
public final class ValidationXsd {

    private ValidationXsd() {}

    /** Charge le XSD depuis le classpath. */
    public static Schema chargerSchema(String ressourceXsd) throws SAXException {
        SchemaFactory sf = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        return sf.newSchema(ValidationXsd.class.getResource("/" + ressourceXsd));
    }

    /** Niveau 1 : le document est-il bien formé ? Retourne le DOM (sensible aux espaces de noms). */
    public static Document parser(InputStream in) throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);                       // indispensable pour XPath avec préfixe
        dbf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        return dbf.newDocumentBuilder().parse(in);
    }

    /** Niveau 2 : le document respecte-t-il le XSD ? Retourne la liste des erreurs (vide = valide). */
    public static List<String> valider(Schema schema, InputStream in) throws IOException, SAXException {
        List<String> erreurs = new ArrayList<>();
        Validator validator = schema.newValidator();
        validator.setErrorHandler(new ErrorHandler() {
            public void warning(SAXParseException e) { erreurs.add("[avertissement] " + format(e)); }
            public void error(SAXParseException e) { erreurs.add(format(e)); }
            public void fatalError(SAXParseException e) throws SAXException { throw e; }
        });
        validator.validate(new StreamSource(in));
        return erreurs;
    }

    private static String format(SAXParseException e) {
        return "ligne " + e.getLineNumber() + " : " + e.getMessage();
    }

    /** Démonstration d'un document MAL FORMÉ (balise non fermée). */
    public static void demoMalForme() {
        String xml = "<facture numero=\"FAC-2026-0099\"><client>Test</facture>";
        try {
            parser(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
            System.out.println("  (inattendu) document accepté");
        } catch (Exception e) {
            System.out.println("  Document mal formé rejeté par le parseur : " + e.getMessage());
        }
    }
}
