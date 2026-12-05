# Architecture de FactuPro

```mermaid
flowchart LR
  subgraph Client["Client JavaFX (factupro-client)"]
    UI[Interface graphique]
    PX[Proxy SOAP généré<br/>par wsimport]
    HC[HttpClient + JSON-B]
  end
  subgraph SOAP["Service SOAP (factupro-soap-server) :8686"]
    SK[Skeleton JAX-WS]
    WS[FactureWS]
  end
  subgraph REST["Service REST (factupro-rest, Tomcat 10) :8080"]
    RS[Jersey : ClientRest / FactureRest]
    DAO[DAO JPA/Hibernate]
  end
  CORE[[factupro-core<br/>Model JPA+JAXB et Metier]]
  DB[(MySQL factupro)]
  XSD[/xml/facture.xsd/]
  UI --> PX -->|SOAP / XML| SK --> WS
  UI --> HC -->|HTTP / JSON| RS --> DAO --> DB
  WS --> CORE
  RS --> CORE
  CORE -.valide avec.-> XSD
  Partenaire[Système d'un client<br/>ou d'un comptable] -->|SOAP / XML| SK
```

## Qui fait quoi

| Besoin | Service | Pourquoi ce choix |
|---|---|---|
| Créer, suivre, modifier les factures au quotidien | **REST + MySQL** (JSON) | CRUD sur des ressources, léger, sans état, facile à consommer depuis une interface |
| Échanger une facture normalisée avec un partenaire, la valider | **SOAP** (WSDL + XSD + JAXB) | Contrat fort et vérifiable, validation stricte, SOAP Fault typés, usage fréquent B2B / administrations |
| Règles de calcul et de validation | **factupro-core (Metier)** | Écrites une seule fois, réutilisées par SOAP, REST et JavaFX |

## Séparation des couches (cours : Model / Metier / Service / Serveur)

| Couche | Package | Contenu |
|---|---|---|
| Modèle | `factupro.model` | `Facture`, `Client`, `LigneFacture`, `Statut` (JPA + JAXB) |
| Métier | `factupro.metier` | `FactureCalculateur`, `FactureValidateur`, `ClientValidateur`, `FactureXml` |
| Service SOAP | `factupro.service` | `IFactureWS` (contrat), `FactureWS` (délègue au métier) |
| Serveur | `factupro.serveur` | `ServeurJWS` (`Endpoint.publish`) |
| DAO | `factupro.dao` | `ClientDAO`, `FactureDAO`, `JpaUtil` |
| Service REST | `factupro.rest` | `ClientRest`, `FactureRest`, mappers d'exceptions |

## Interopérabilité
- Le client SOAP n'utilise **aucune classe du serveur** : ses classes sont générées depuis le WSDL.
- Le XML échangé est décrit par `xml/facture.xsd` ; n'importe quel langage peut le produire et le valider.
- REST échange du JSON standard ; Postman suffit pour le tester.
