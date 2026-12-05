# Script de la vidéo explicative (B4) — durée visée : 6 à 8 minutes (à confirmer avec les enseignants)

| Minutage | Contenu | À l'écran |
|---|---|---|
| 0:00-0:40 | Problème : la facturation électronique devient obligatoire en Tunisie (El Fatoora / TTN, format XML TEIF), les PME manquent d'outils simples. Utilisateurs : PME, comptables, clients. | Titre + schéma du contexte |
| 0:40-2:00 | Architecture : diagramme `docs/architecture.md`. Trois blocs + module `core`. | Diagramme |
| 2:00-3:15 | Choix technologiques : **SOAP** pour l'échange normalisé (contrat WSDL/XSD, validation stricte, SOAP Fault) ; **REST** pour la gestion (CRUD, JSON, sans état) ; **MySQL** car données relationnelles (facture <-> client <-> lignes, contraintes d'intégrité) ; **JavaFX** car application de bureau pour le quotidien. | Code `IFactureWS`, `FactureRest` |
| 3:15-4:00 | XML : `facture.xsd` (patterns, énumérations, `xs:unique`), XPath, validation. | Terminal `DemoXml` |
| 4:00-6:30 | **Démonstration** (parcours de `plan-tests.md`, point 4) + SoapUI (Fault) + Postman (409). | Application + SoapUI + Postman |
| 6:30-7:30 | Lien avec les applications réparties : WSDL = contrat (comme l'IDL de CORBA), proxy/skeleton, REST = ressources ; vs RMI (Java seulement). Limites et évolutions. | Tableau B6 du rapport |
