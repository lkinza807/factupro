# Plan du rapport PDF (à compléter avec VOS captures et VOS mots)

> Rédigez le rapport vous-mêmes à partir de ce plan : les paragraphes proposés sont des bases à reformuler
> et à vérifier sur votre application réelle.

## 1. Présentation du sujet (B5)
- **Problème** : depuis le 1er janvier 2026, la facturation électronique s'étend en Tunisie aux prestations de
  services ; elle passe par la plateforme El Fatoora (TTN) au format XML TEIF. Les PME ont besoin d'un outil
  simple pour créer, suivre et exporter des factures cohérentes sans logiciel comptable complet.
- **Utilisateurs** : gérant de PME (saisie quotidienne), comptable (réception/contrôle XML), client (partenaire).
- **Ce qui distingue le sujet** (vs calculatrice/étudiants/livres du cours) : domaine réglementé, règles métier
  réelles (TVA 0/7/13/19 %, timbre fiscal 1 TND, 3 décimales), cycle de vie des statuts, numérotation continue,
  double canal REST (usage) + SOAP (échange normalisé).
- **Limites assumées** : le format est *inspiré* de TEIF et simplifié ; pas de signature électronique ni de
  transmission réelle à TTN (évolutions possibles).
  *(Vérifiez les références réglementaires auprès des sources officielles avant de les citer.)*

## 2. Architecture (A2)
Schéma `docs/architecture.md`. Justifier : répartition en services (SOAP / REST), séparation Model-Metier-Service,
module `core` partagé, interopérabilité (WSDL, XSD, JSON).

## 3. XML, XSD, XPath (A1)
Extraits de `xml/facture.xml`, `xml/facture.xsd` (types, patterns, `xs:unique`), tableau des requêtes XPath
(sortie de `DemoXml`), capture de la validation du fichier invalide, XSLT (`target/factures.html`).

## 4. Service SOAP (A3) — cycle de vie
Un schéma en 6 étapes avec captures : annotations (`IFactureWS`) -> publication (`ServeurJWS`) -> WSDL et
`?xsd=1` -> proxy généré (`mvn jaxws:wsimport`) -> appel client (JavaFX) -> tests SoapUI + SOAP Fault.
JAXB : `Facture` <-> XML (`FactureXml`), adaptateur `LocalDateAdapter`.

## 5. Service REST + base (B1, B2)
Tableau des endpoints (voir en-têtes de `ClientRest`/`FactureRest`), schéma de la base (3 tables),
tableau CRUD <-> verbe HTTP <-> méthode DAO <-> SQL, règles de cohérence (validation, 404, 409, 400,
statut BROUILLON seul modifiable, totaux recalculés côté serveur), captures Postman (collection exécutée).

## 6. Interface graphique (B3)
Captures de chaque onglet, affichage d'une erreur REST (409) et d'un SOAP Fault.

## 7. Services web et applications réparties (B6)
| Concept du cours | Où dans FactuPro |
|---|---|
| Application répartie | Client JavaFX, service SOAP, service REST et MySQL sont 4 processus pouvant tourner sur 4 machines |
| Service / orientation service | `FactureWS` (opérations métier), ressources `/clients` et `/factures` |
| Contrat (WSDL) | `http://localhost:8686/FactureService?wsdl` — équivalent de l'IDL de CORBA |
| Proxy (stub) | classes générées par `wsimport` utilisées par `SoapClient` |
| Skeleton | généré par JAX-WS côté serveur : décode l'enveloppe SOAP, appelle `FactureWS`, renvoie la réponse |
| Ressource REST | `/api/factures/{id}` identifiée par URI, manipulée par GET/POST/PUT/DELETE |
| Interopérabilité | XML/XSD et JSON, HTTP : le client pourrait être en Python ou .NET |

**Positionnement par rapport aux middlewares** : RMI relie des objets Java entre eux (couplage fort,
sérialisation Java, ports spécifiques) ; CORBA est multi-langage via IDL et ORB mais lourd à déployer ;
les services web reprennent l'idée (contrat + proxy/skeleton) en s'appuyant sur HTTP et XML/JSON, donc
traversent les pare-feu et fonctionnent entre organisations différentes, ce qu'exige l'échange de factures.

## 8. Conclusion et perspectives
Signature électronique, transmission TTN, authentification (JWT), pagination, tests automatisés d'intégration.
