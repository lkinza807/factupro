package factupro.service;

import factupro.dto.RapportValidation;
import factupro.model.Facture;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;

/**
 * CONTRAT du service SOAP (le WSDL en est généré).
 * Rôle : échange formel et normalisé de factures avec les systèmes des clients et des comptables.
 */
@WebService(name = "FactureWS", targetNamespace = Constantes.NS_SOAP)
public interface IFactureWS {

    /** Recalcule HT, TVA, timbre et TTC d'une facture après validation métier. */
    @WebMethod(operationName = "calculerTotaux")
    @WebResult(name = "facture")
    Facture calculerTotaux(@WebParam(name = "facture") Facture facture) throws FactureInvalideException;

    /** Sérialise la facture en XML conforme au XSD (format d'échange normalisé). */
    @WebMethod(operationName = "genererXml")
    @WebResult(name = "xml")
    String genererXml(@WebParam(name = "facture") Facture facture) throws FactureInvalideException;

    /** Contrôle un document XML reçu d'un partenaire : renvoie un rapport (pas d'exception). */
    @WebMethod(operationName = "validerXml")
    @WebResult(name = "rapport")
    RapportValidation validerXml(@WebParam(name = "xml") String xml);

    /** Importe un document XML : le convertit en objet (JAXB) ou lève un SOAP Fault s'il est invalide. */
    @WebMethod(operationName = "importerXml")
    @WebResult(name = "facture")
    Facture importerXml(@WebParam(name = "xml") String xml) throws FactureInvalideException;
}
