package factupro.serveur;

import factupro.service.FactureWS;
import jakarta.xml.ws.Endpoint;

/**
 * Publication autonome du service (sans serveur d'applications), comme au chapitre 3.
 * WSDL : http://localhost:8686/FactureService?wsdl     XSD généré : ...?xsd=1
 */
public class ServeurJWS {

    public static void main(String[] args) {
        String url = System.getProperty("factupro.soap.url", "http://localhost:8686/FactureService");
        Endpoint.publish(url, new FactureWS());
        System.out.println("Service SOAP publié à : " + url);
        System.out.println("  Contrat WSDL      : " + url + "?wsdl");
        System.out.println("  XSD généré (JAXB) : " + url + "?xsd=1");
    }
}
