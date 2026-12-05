package factupro.metier;

import factupro.model.Facture;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import javax.xml.XMLConstants;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamReader;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * Conversion objet métier <-> XML avec JAXB (chapitre 5) + validation XSD (A1).
 * Le XSD est celui du dossier xml/, embarqué dans le jar sous /xsd/facture.xsd.
 */
public final class FactureXml {

    private static final JAXBContext CONTEXTE;
    private static final Schema SCHEMA;

    static {
        try {
            CONTEXTE = JAXBContext.newInstance(Facture.class);
            SCHEMA = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI)
                    .newSchema(FactureXml.class.getResource("/xsd/facture.xsd"));
        } catch (JAXBException | SAXException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private FactureXml() {}

    /** Sérialisation JAXB : objet Facture -> texte XML (indenté, UTF-8). */
    public static String versXml(Facture f) {
        try {
            Marshaller m = CONTEXTE.createMarshaller();
            m.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
            m.setProperty(Marshaller.JAXB_ENCODING, "UTF-8");
            StringWriter w = new StringWriter();
            m.marshal(f, w);
            return w.toString();
        } catch (JAXBException e) {
            throw new IllegalStateException("Sérialisation JAXB impossible", e);
        }
    }

    /** Validation XSD d'un texte XML. Retourne la liste des erreurs (vide = conforme). */
    public static List<String> valider(String xml) {
        List<String> erreurs = new ArrayList<>();
        if (xml == null || xml.isBlank()) {
            erreurs.add("Document XML vide");
            return erreurs;
        }
        try {
            Validator v = SCHEMA.newValidator();
            // Sécurité (XXE) : aucune ressource externe n'est chargée
            v.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            v.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            v.setErrorHandler(new ErrorHandler() {
                public void warning(SAXParseException e) { }
                public void error(SAXParseException e) { erreurs.add(formater(e)); }
                public void fatalError(SAXParseException e) throws SAXException { throw e; }
            });
            v.validate(new StreamSource(new StringReader(xml)));
        } catch (SAXParseException e) {
            erreurs.add("Document mal formé - " + formater(e));
        } catch (SAXException | IOException e) {
            erreurs.add("Validation impossible : " + e.getMessage());
        }
        return erreurs;
    }

    /** Désérialisation JAXB : texte XML -> objet Facture, après validation XSD. */
    public static Facture depuisXml(String xml) {
        List<String> erreurs = valider(xml);
        if (!erreurs.isEmpty()) throw new XmlInvalideException(erreurs);
        try {
            XMLInputFactory xif = XMLInputFactory.newFactory();
            xif.setProperty(XMLInputFactory.SUPPORT_DTD, false);
            xif.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
            XMLStreamReader lecteur = xif.createXMLStreamReader(new StringReader(xml));
            return (Facture) CONTEXTE.createUnmarshaller().unmarshal(lecteur);
        } catch (Exception e) {
            // Cas typique : le document est valide mais sa racine est <factures> au lieu de <facture>
            throw new XmlInvalideException(List.of("Un seul élément racine <facture> est attendu (" + e.getMessage() + ")"));
        }
    }

    private static String formater(SAXParseException e) {
        return "ligne " + e.getLineNumber() + " : " + e.getMessage();
    }
}
