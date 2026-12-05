package factupro.model;

import jakarta.persistence.*;
import jakarta.xml.bind.annotation.*;

import java.io.Serializable;

/** Client (ou partenaire) destinataire des factures. */
@Entity
@Table(name = "clients")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"nom", "matriculeFiscal", "email", "adresse"})
public class Client implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @XmlTransient                       // identifiant technique : hors contrat XML
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(name = "matricule_fiscal", nullable = false, unique = true, length = 30)
    private String matriculeFiscal;

    @Column(length = 120)
    private String email;

    @Column(length = 255)
    private String adresse;

    public Client() {}    // constructeur vide obligatoire (JPA, JAXB, JSON-B)

    public Client(String nom, String matriculeFiscal, String email, String adresse) {
        this.nom = nom;
        this.matriculeFiscal = matriculeFiscal;
        this.email = email;
        this.adresse = adresse;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getMatriculeFiscal() { return matriculeFiscal; }
    public void setMatriculeFiscal(String matriculeFiscal) { this.matriculeFiscal = matriculeFiscal; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    @Override
    public String toString() { return nom; }   // affichage dans les ComboBox JavaFX
}
