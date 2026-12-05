package factupro.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import java.util.ArrayList;
import java.util.List;

/** Résultat de la validation d'un document XML : conforme ou liste d'erreurs. */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "RapportValidation", propOrder = {"valide", "erreurs"})
public class RapportValidation {

    private boolean valide;

    @XmlElement(name = "erreur")
    private List<String> erreurs = new ArrayList<>();

    public RapportValidation() {}

    public RapportValidation(List<String> erreurs) {
        this.erreurs = erreurs;
        this.valide = erreurs.isEmpty();
    }

    public boolean isValide() { return valide; }
    public void setValide(boolean valide) { this.valide = valide; }
    public List<String> getErreurs() { return erreurs; }
    public void setErreurs(List<String> erreurs) { this.erreurs = erreurs; }
}
