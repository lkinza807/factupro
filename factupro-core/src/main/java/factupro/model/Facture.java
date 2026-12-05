package factupro.model;

import jakarta.persistence.*;
import jakarta.xml.bind.annotation.*;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Facture électronique. Une seule classe, trois usages :
 *  - entité JPA   -> table « factures » (service REST + MySQL),
 *  - objet JAXB   -> élément XML <facture> conforme à xml/facture.xsd (service SOAP),
 *  - DTO JSON     -> échanges du service REST (JSON-B).
 * L'ordre de propOrder doit suivre l'ordre de xs:sequence dans le XSD.
 */
@Entity
@Table(name = "factures")
@XmlRootElement(name = "facture")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"dateEmission", "dateEcheance", "devise", "client", "lignes",
                      "totalHT", "totalTva", "timbreFiscal", "totalTTC"})
public class Facture implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @XmlTransient
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    @XmlAttribute(name = "numero", required = true)
    private String numero;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    @XmlAttribute(name = "statut", required = true)
    private Statut statut = Statut.BROUILLON;

    @Column(name = "date_emission", nullable = false)
    @XmlElement(required = true)
    @XmlJavaTypeAdapter(LocalDateAdapter.class)
    @XmlSchemaType(name = "date")
    private LocalDate dateEmission;

    @Column(name = "date_echeance", nullable = false)
    @XmlElement(required = true)
    @XmlJavaTypeAdapter(LocalDateAdapter.class)
    @XmlSchemaType(name = "date")
    private LocalDate dateEcheance;

    @Column(nullable = false, length = 3)
    @XmlElement(required = true)
    private String devise = "TND";

    @ManyToOne(optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    @XmlElement(required = true)
    private Client client;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "facture_id", nullable = false)
    @XmlElementWrapper(name = "lignes", required = true)
    @XmlElement(name = "ligne")
    private List<LigneFacture> lignes = new ArrayList<>();

    @Column(name = "total_ht", nullable = false, precision = 15, scale = 3)
    @XmlElement(required = true)
    private BigDecimal totalHT = BigDecimal.ZERO.setScale(3);

    @Column(name = "total_tva", nullable = false, precision = 15, scale = 3)
    @XmlElement(required = true)
    private BigDecimal totalTva = BigDecimal.ZERO.setScale(3);

    @Column(name = "timbre_fiscal", nullable = false, precision = 15, scale = 3)
    @XmlElement(required = true)
    private BigDecimal timbreFiscal = BigDecimal.ZERO.setScale(3);

    @Column(name = "total_ttc", nullable = false, precision = 15, scale = 3)
    @XmlElement(required = true)
    private BigDecimal totalTTC = BigDecimal.ZERO.setScale(3);

    public Facture() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public Statut getStatut() { return statut; }
    public void setStatut(Statut statut) { this.statut = statut; }
    public LocalDate getDateEmission() { return dateEmission; }
    public void setDateEmission(LocalDate dateEmission) { this.dateEmission = dateEmission; }
    public LocalDate getDateEcheance() { return dateEcheance; }
    public void setDateEcheance(LocalDate dateEcheance) { this.dateEcheance = dateEcheance; }
    public String getDevise() { return devise; }
    public void setDevise(String devise) { this.devise = devise; }
    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
    public List<LigneFacture> getLignes() { return lignes; }
    public void setLignes(List<LigneFacture> lignes) { this.lignes = lignes; }
    public BigDecimal getTotalHT() { return totalHT; }
    public void setTotalHT(BigDecimal totalHT) { this.totalHT = totalHT; }
    public BigDecimal getTotalTva() { return totalTva; }
    public void setTotalTva(BigDecimal totalTva) { this.totalTva = totalTva; }
    public BigDecimal getTimbreFiscal() { return timbreFiscal; }
    public void setTimbreFiscal(BigDecimal timbreFiscal) { this.timbreFiscal = timbreFiscal; }
    public BigDecimal getTotalTTC() { return totalTTC; }
    public void setTotalTTC(BigDecimal totalTTC) { this.totalTTC = totalTTC; }
}
