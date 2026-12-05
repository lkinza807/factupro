package factupro.metier;

import java.util.List;

/** Document XML refusé (mal formé ou non conforme au XSD). Le service SOAP la convertit en SOAP Fault. */
public class XmlInvalideException extends RuntimeException {

    private final List<String> erreurs;

    public XmlInvalideException(List<String> erreurs) {
        super("Document XML invalide : " + String.join(" ; ", erreurs));
        this.erreurs = erreurs;
    }

    public List<String> getErreurs() { return erreurs; }
}
