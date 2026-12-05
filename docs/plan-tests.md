# Plan de tests (à illustrer par des captures dans le rapport)

## 1. XML / XSD / XPath (A1)
`cd factupro-xml && mvn -q compile exec:java` : doit afficher « Valide selon facture.xsd : oui » pour `facture.xml`, 11 messages
pour `facture-invalide.xml`, les résultats XPath et créer `target/factures.html`.

## 2. SOAP avec SoapUI (A3)
1. Démarrer le serveur (`factupro-soap-server`, `mvn exec:java`).
2. SoapUI -> New SOAP Project -> `http://localhost:8686/FactureService?wsdl`.
3. Consulter aussi `http://localhost:8686/FactureService?xsd=1` (XSD généré par JAXB).

| Test | Requête | Résultat attendu |
|---|---|---|
| T1 `calculerTotaux` | facture valide, totaux à 0 | totaux recalculés (ex. 825.000 / 141.750 / 1.000 / 967.750) |
| T2 `genererXml` | facture valide | XML conforme au XSD |
| T3 `validerXml` | contenu de `xml/facture-invalide.xml` | `valide=false` + liste d'erreurs |
| T4 `validerXml` | un `<facture>` valide | `valide=true` |
| T5 `importerXml` | XML invalide | **SOAP Fault** `FactureInvalide` |
| T6 `calculerTotaux` | taux de TVA = 20 | **SOAP Fault** « taux de TVA autorisés » |

Astuce : SoapUI génère les squelettes de requêtes à partir du WSDL ; remplissez-les.

## 3. REST avec Postman (B1, B2)
Importer `docs/FactuPro.postman_collection.json` (variable `base`). Chaque requête contient un test de code
HTTP (200, 201, 204, 400, 404, 409). Exécuter la collection avec le **Collection Runner** après un
`mysql < database/factupro.sql` pour partir d'un état connu.

## 4. Interface JavaFX (B3)
Parcours de démonstration : créer un client -> créer une facture -> l'émettre -> exporter en XML (SOAP) ->
ouvrir `facture-invalide.xml` dans l'onglet « Échange XML » -> valider / importer (Fault) -> supprimer une
facture émise (erreur 409 affichée) -> arrêter Tomcat et cliquer « Actualiser » (message « service injoignable »).
