package factupro.service;

import factupro.dto.FactureInvalideInfo;
import jakarta.xml.ws.WebFault;

/**
 * Exception métier convertie par JAX-WS en SOAP Fault :
 * <faultstring> = message, <detail> = FactureInvalideInfo (liste des erreurs).
 */
@WebFault(name = "FactureInvalide", targetNamespace = Constantes.NS_SOAP)
public class FactureInvalideException extends Exception {

    private final FactureInvalideInfo faultInfo;

    public FactureInvalideException(String message, FactureInvalideInfo faultInfo) {
        super(message);
        this.faultInfo = faultInfo;
    }

    public FactureInvalideException(String message, FactureInvalideInfo faultInfo, Throwable cause) {
        super(message, cause);
        this.faultInfo = faultInfo;
    }

    public FactureInvalideInfo getFaultInfo() { return faultInfo; }
}
