package factupro.service;

import factupro.dto.FactureInvalideInfo;
import factupro.dto.RapportValidation;
import factupro.metier.FactureCalculateur;
import factupro.metier.FactureValidateur;
import factupro.metier.FactureXml;
import factupro.metier.XmlInvalideException;
import factupro.model.Facture;
import jakarta.jws.WebService;

import java.util.List;

/**
 * Implémentation du service : elle ne contient AUCUNE logique, elle délègue à la couche Metier
 * (séparation modèle / métier / service). Le « skeleton » qui décode le SOAP est généré par JAX-WS.
 */
@WebService(endpointInterface = "factupro.service.IFactureWS",
            serviceName = "FactureWSService",
            portName = "FactureWSPort",
            targetNamespace = Constantes.NS_SOAP)
public class FactureWS implements IFactureWS {

    @Override
    public Facture calculerTotaux(Facture facture) throws FactureInvalideException {
        exigerValide(facture);
        FactureCalculateur.calculerTotaux(facture);
        return facture;
    }

    @Override
    public String genererXml(Facture facture) throws FactureInvalideException {
        exigerValide(facture);
        FactureCalculateur.calculerTotaux(facture);       // ne jamais faire confiance aux totaux reçus
        String xml = FactureXml.versXml(facture);          // JAXB : objet -> XML
        List<String> erreurs = FactureXml.valider(xml);    // garde-fou : le XML émis respecte le XSD
        if (!erreurs.isEmpty()) throw fault("XML généré non conforme au XSD", erreurs);
        return xml;
    }

    @Override
    public RapportValidation validerXml(String xml) {
        return new RapportValidation(FactureXml.valider(xml));
    }

    @Override
    public Facture importerXml(String xml) throws FactureInvalideException {
        try {
            return FactureXml.depuisXml(xml);              // JAXB : XML -> objet
        } catch (XmlInvalideException e) {
            throw fault("Document XML invalide", e.getErreurs());
        }
    }

    private void exigerValide(Facture facture) throws FactureInvalideException {
        List<String> erreurs = FactureValidateur.valider(facture);
        if (!erreurs.isEmpty()) throw fault("Facture invalide", erreurs);
    }

    /** Le message du Fault contient aussi les erreurs : un client SoapUI les voit dans <faultstring>. */
    private FactureInvalideException fault(String message, List<String> erreurs) {
        return new FactureInvalideException(message + " : " + String.join(" ; ", erreurs),
                                            new FactureInvalideInfo(erreurs));
    }
}
