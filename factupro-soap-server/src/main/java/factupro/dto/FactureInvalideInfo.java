package factupro.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import java.util.ArrayList;
import java.util.List;

/** Détail transporté dans le <detail> du SOAP Fault « FactureInvalide ». */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "FactureInvalideInfo")
public class FactureInvalideInfo {

    @XmlElement(name = "erreur")
    private List<String> erreurs = new ArrayList<>();

    public FactureInvalideInfo() {}
    public FactureInvalideInfo(List<String> erreurs) { this.erreurs = erreurs; }

    public List<String> getErreurs() { return erreurs; }
    public void setErreurs(List<String> erreurs) { this.erreurs = erreurs; }
}
