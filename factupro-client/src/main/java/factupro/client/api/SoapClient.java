package factupro.client.api;

import factupro.model.Facture;
import factupro.model.LigneFacture;
import tn.sfax.factupro.ws.FactureWS;
import tn.sfax.factupro.ws.FactureWSService;
import tn.sfax.factupro.ws.RapportValidation;

import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;
import jakarta.xml.ws.Holder; // <-- IMPORT AJOUTÉ ICI
import java.time.LocalDate;

/**
 * Consommation du service SOAP via le PROXY généré par wsimport à partir du WSDL
 * (packages tn.sfax.factupro.ws et tn.sfax.factupro.facture, dans target/generated-sources/wsimport).
 * Appeler une méthode du proxy = envoyer une enveloppe SOAP en HTTP POST ; la réponse XML est
 * désérialisée en objets Java. Les classes générées n'ont rien en commun avec celles du serveur :
 * seul le contrat WSDL/XSD les relie (interopérabilité).
 */
public class SoapClient {

    private FactureWS port;      // créé à la première utilisation (le WSDL est téléchargé à ce moment)

    private synchronized FactureWS port() {
        if (port == null) {
            port = new FactureWSService().getFactureWSPort();
        }
        return port;
    }

    /** Opération genererXml : retourne le XML normalisé (conforme au XSD) de la facture. */
    public String genererXml(Facture f) throws Exception {
        return port().genererXml(versSoap(f));
    }

    /** Opération calculerTotaux : le service recalcule et renvoie la facture ; on en présente les totaux. */
    public String calculerTotaux(Facture f) throws Exception {
        // Création du Holder exigé par la signature SOAP générée
        Holder<tn.sfax.factupro.facture.Facture> holder =
                new Holder<>(versSoap(f));

        // Appel de la méthode
        port().calculerTotaux(holder);

        // Récupération du résultat
        tn.sfax.factupro.facture.Facture r = holder.value;

        return "Total HT  : " + r.getTotalHT() + "\n"
                + "TVA       : " + r.getTotalTva() + "\n"
                + "Timbre    : " + r.getTimbreFiscal() + "\n"
                + "Total TTC : " + r.getTotalTTC() + " " + r.getDevise();
    }

    /** Opération validerXml : rapport de conformité d'un document reçu. */
    public String validerXml(String xml) {
        RapportValidation rapport = port().validerXml(xml);
        if (rapport.isValide()) return "Document CONFORME au XSD.";
        StringBuilder sb = new StringBuilder("Document NON conforme (" + rapport.getErreur().size() + " erreur(s)) :\n");
        for (String e : rapport.getErreur()) sb.append(" - ").append(e).append('\n');
        return sb.toString();
    }

    /** Opération importerXml : XML -> objet (JAXB côté serveur) ; SOAP Fault si le document est invalide. */
    public String importerXml(String xml) throws Exception {
        tn.sfax.factupro.facture.Facture r = port().importerXml(xml);
        return "Facture importée : " + r.getNumero() + " (" + r.getStatut() + ")\n"
                + "Client    : " + r.getClient().getNom() + "\n"
                + "Lignes    : " + r.getLignes().getLigne().size() + "\n"
                + "Total TTC : " + r.getTotalTTC() + " " + r.getDevise();
    }

    // ------------------------------------------------------------------ conversion modèle -> types générés
    private static tn.sfax.factupro.facture.Facture versSoap(Facture f) throws Exception {
        tn.sfax.factupro.facture.Facture g = new tn.sfax.factupro.facture.Facture();
        g.setNumero(f.getNumero() == null ? "FAC-0000-0000" : f.getNumero());
        g.setStatut(tn.sfax.factupro.facture.Statut.valueOf(f.getStatut().name()));
        g.setDateEmission(date(f.getDateEmission()));
        g.setDateEcheance(date(f.getDateEcheance()));
        g.setDevise(f.getDevise());

        tn.sfax.factupro.facture.Client c = new tn.sfax.factupro.facture.Client();
        c.setNom(f.getClient().getNom());
        c.setMatriculeFiscal(f.getClient().getMatriculeFiscal());
        c.setEmail(f.getClient().getEmail());
        c.setAdresse(f.getClient().getAdresse());
        g.setClient(c);

        tn.sfax.factupro.facture.Facture.Lignes lignes = new tn.sfax.factupro.facture.Facture.Lignes();
        for (LigneFacture l : f.getLignes()) {
            tn.sfax.factupro.facture.LigneFacture gl = new tn.sfax.factupro.facture.LigneFacture();
            gl.setDescription(l.getDescription());
            gl.setQuantite(l.getQuantite());
            gl.setPrixUnitaireHT(l.getPrixUnitaireHT());
            gl.setTauxTva(l.getTauxTva());
            lignes.getLigne().add(gl);
        }
        g.setLignes(lignes);

        g.setTotalHT(f.getTotalHT());
        g.setTotalTva(f.getTotalTva());
        g.setTimbreFiscal(f.getTimbreFiscal());
        g.setTotalTTC(f.getTotalTTC());
        return g;
    }

    private static XMLGregorianCalendar date(LocalDate d) throws Exception {
        return DatatypeFactory.newInstance().newXMLGregorianCalendar(d.toString());   // xs:date "AAAA-MM-JJ"
    }
}