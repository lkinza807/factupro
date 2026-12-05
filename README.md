# FactuPro — facturation électronique pour PME (XML · SOAP · REST)

Mini-projet « Architecture SOA et services web » — LSI3, Faculté des Sciences de Sfax, 2026-2027.

FactuPro permet de **créer, suivre et exporter des factures électroniques** (format XML inspiré de TEIF/El Fatoora)
avec une interface simple, et d'**échanger automatiquement** ces factures avec les systèmes de clients et comptables.

## Contenu du dépôt

| Dossier | Rôle | Critère du sujet |
|---|---|---|
| `xml/` | `facture.xml`, `facture.xsd`, `facture.xsl`, `facture-invalide.xml` | A1 |
| `factupro-xml/` | Démo JAXP : bien-formé, XSD, XPath, XSLT | A1 |
| `factupro-core/` | Modèle (JPA + JAXB) et couche métier, tests JUnit | A2, A3 |
| `factupro-soap-server/` | Service SOAP (Jakarta XML Web Services + JAXB) | A3 |
| `factupro-rest/` | Service REST (Jersey) + JPA/Hibernate + MySQL (WAR) | B1, B2 |
| `factupro-client/` | Interface JavaFX (consomme REST et SOAP) | B3 |
| `database/factupro.sql` | Création de la base + jeu de test | livrable |
| `docs/` | Architecture, plan de tests, collection Postman, plan de rapport, script vidéo, fiche de feedback | B4, B6 |

## Prérequis
JDK 17+, Maven 3.9+, MySQL 8, Tomcat 10.1, SoapUI et Postman (pour les tests), accès Internet pour Maven.

## Installation et lancement (dans cet ordre)

### 1. Base de données
```bash
mysql -u root -p < database/factupro.sql
```
Identifiants par défaut : `root` sans mot de passe sur `localhost:3306`. Pour changer, définir les variables
d'environnement `FACTUPRO_DB_URL`, `FACTUPRO_DB_USER`, `FACTUPRO_DB_PASSWORD` avant de démarrer Tomcat
(ou modifier `factupro-rest/src/main/resources/META-INF/persistence.xml`).

### 2. Construire le projet (xml, core, soap-server, rest)
```bash
mvn clean install            # ajouter -DskipTests pour ignorer les tests unitaires
```

### 3. Démo XML (A1)
```bash
cd factupro-xml && mvn -q compile exec:java
```

### 4. Service SOAP (A3)
```bash
cd factupro-soap-server && mvn exec:java
```
WSDL : <http://localhost:8686/FactureService?wsdl> — XSD généré : <http://localhost:8686/FactureService?xsd=1>
Laisser ce terminal ouvert.

### 5. Service REST (B1, B2)
Copier `factupro-rest/target/factupro-rest.war` dans `webapps/` de Tomcat 10 puis démarrer Tomcat.
Test : <http://localhost:8080/factupro-rest/api/sante> et `/api/clients`.

### 6. Client JavaFX (B3) — le serveur SOAP doit être démarré
```bash
cd factupro-client
mvn clean javafx:run
```
La compilation exécute `wsimport` (téléchargement du WSDL du serveur) et génère le proxy dans
`target/generated-sources/wsimport` (packages `tn.sfax.factupro.ws` et `tn.sfax.factupro.facture`).
URL REST modifiable : `-Dfactupro.rest.url=http://hote:8080/factupro-rest/api`.

## Tests
Voir `docs/plan-tests.md` (SoapUI, Postman, parcours JavaFX).

## Dépannage
- **Erreur de compilation du client sur une classe générée** : ouvrir les sources dans
  `target/generated-sources/wsimport` et ajuster les noms (`getErreur()`, `Facture.Lignes`, types de date) dans `SoapClient`.
- **`Access denied` MySQL** : voir variables d'environnement ci-dessus.
- **Port 8686 ou 8080 occupé** : `-Dfactupro.soap.url=http://localhost:8787/FactureService` pour le SOAP ;
  penser alors à modifier `wsdlUrl` dans `factupro-client/pom.xml`.
