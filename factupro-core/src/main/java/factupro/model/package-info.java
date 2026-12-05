/**
 * Couche MODÈLE : entités JPA (persistance) annotées JAXB (échange XML).
 * Même principe que la classe Resultat du cours (@Entity + @XmlRootElement).
 */
@XmlSchema(namespace = "http://factupro.sfax.tn/facture",
           elementFormDefault = XmlNsForm.QUALIFIED,
           xmlns = @XmlNs(prefix = "", namespaceURI = "http://factupro.sfax.tn/facture"))
package factupro.model;

import jakarta.xml.bind.annotation.XmlNs;
import jakarta.xml.bind.annotation.XmlNsForm;
import jakarta.xml.bind.annotation.XmlSchema;
