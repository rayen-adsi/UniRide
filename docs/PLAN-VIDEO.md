# Plan conseillé pour la vidéo (6 à 8 minutes)

| Temps | Partie | À montrer |
|---|---|---|
| 0:00 – 0:40 | **Le problème** (B5) | Les trajets fac / week-end à Sfax, les limites des groupes Facebook, les 3 atouts d'UniRide |
| 0:40 – 2:00 | **Architecture** (B4, A2) | `docs/uml/6-deploiement.png` : navigateur → REST → MySQL, REST → proxy → SOAP → XML. Pourquoi SOAP pour l'université, REST pour l'application, MySQL pour les données relationnelles |
| 2:00 – 2:40 | **XML / XSD / XPath** (A1) | `universite.xsd` (pattern, enumeration, key/keyref) puis exécution de `DemoXPath`. Bonus : modifier un numéro en 7 chiffres → le serveur refuse de démarrer |
| 2:40 – 3:50 | **Cycle de vie SOAP** (A3) | Annotations du service → `Endpoint.publish` → `?wsdl` et `?xsd=1` → SoapUI (succès puis SOAP Fault « diplômé ») → `DemoClientSoap` (proxy wsimport) |
| 3:50 – 6:30 | **Démo de l'application** (B1, B2, B3) | Inscription de Nour (vérifiée par SOAP, confettis) · tentative avec Karim (diplômé) → message clair · Yasmine publie un trajet avec le prix conseillé · Mariem demande une place · Yasmine reçoit la notification (cloche) et accepte · les places diminuent · messagerie · annulation → la place revient |
| 6:30 – 7:00 | **Postman** (B1, B2) | Lancer la collection : codes 201, 400, 403, 404, 409 et un `GET /trajets` en XML |
| 7:00 – 8:00 | **Applications réparties** (B6) | Tableau proxy / skeleton / contrat / ressource, comparaison RMI / CORBA. Idéal : le serveur SOAP sur un autre PC (démo deux machines) |

**Conseils**
- Réinitialise la base (`database/uniride.sql`) juste avant d'enregistrer.
- Ouvre deux navigateurs (ou une fenêtre privée) : un pour la conductrice, un pour la passagère. On voit ainsi la notification arriver en direct.
- Garde la console du serveur SOAP visible : chaque appel y est affiché (`[SOAP] verifierEtudiant(...)`).
