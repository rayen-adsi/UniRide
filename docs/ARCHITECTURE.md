# Architecture SOA de UniRide

Ce document sert de base au **rapport** et à la **vidéo**. Il couvre les critères A2 (notions du cours), A3 (cycle de vie SOAP), B4 (justification des choix) et B6 (services web et applications réparties).

![Déploiement](uml/6-deploiement.png)

## 1. Le problème traité (B5)

À Sfax, beaucoup d'étudiants font chaque jour le trajet entre la banlieue (Sakiet Ezzit, Thyna…) et la fac, ou rentrent chez eux le week-end (Tunis, Sousse, Gabès…). Les louages sont pleins aux heures de pointe, tandis que des étudiants conducteurs roulent avec des places vides. Les groupes Facebook de covoiturage existent, mais ils posent trois problèmes :

1. **Confiance** : on ne sait pas si la personne est vraiment étudiante.
2. **Prix** : aucun repère pour fixer un prix juste.
3. **Organisation** : les demandes se perdent dans les commentaires et les places ne sont pas suivies.

**Ce qui distingue UniRide :**
- vérification du statut étudiant auprès du **registre officiel** (service SOAP) ;
- **prix conseillé** calculé selon la distance réelle et le coût du carburant (service SOAP) ;
- option **« entre étudiantes »**, basée sur le genre fourni par le registre (donnée fiable, non déclarative) ;
- suivi des places en temps réel, notifications, messagerie privée et **impact CO₂**.

## 2. Découpage en services (A2)

| Service | Technologie | Responsabilité | Pourquoi ce style ? |
|---|---|---|---|
| **RegistreUniversite** | SOAP (JAX-WS + JAXB) | Dire si un étudiant est inscrit et donner son identité officielle | C'est un système **institutionnel externe** : l'université impose un **contrat formel** (WSDL) et des types stricts (XSD). Deux organisations différentes communiquent sans partager de code. |
| **Tarification** | SOAP (JAX-WS + JAXB) | Calculer un prix conseillé et fournir le référentiel des villes et des points de rendez-vous | Service de calcul **réutilisable** par d'autres applications (louages, transport universitaire), décrit par un contrat stable. |
| **API UniRide** | REST (JAX-RS / Jersey) + MySQL | Étudiants, trajets, demandes, messages, notifications | Des **ressources** manipulées par un navigateur en **JSON** avec des opérations CRUD : c'est le cas d'usage naturel de REST (léger, verbes HTTP, codes de statut). |
| **Interface web** | HTML / CSS / JavaScript | Afficher les données et les erreurs, actualiser périodiquement | Aucun logiciel à installer, fonctionne sur PC et téléphone. |

**Pourquoi MySQL ?** Les données sont fortement **relationnelles** (un trajet a des demandes, une demande a des messages…) et ont besoin de **contraintes** (clés étrangères, `UNIQUE`, `CHECK`) et de **transactions** (accepter une demande = 3 écritures qui réussissent ensemble ou pas du tout).

**Pourquoi des fichiers XML pour l'université ?** Ils simulent la base du système d'information de l'université, qui est indépendante de UniRide. Le XSD joue le rôle du schéma de base de données (types, clés `xs:key`, références `xs:keyref`, unicité `xs:unique`), et XPath celui du langage de requête.

## 3. Séparation des couches (A2)

Les deux projets suivent la même organisation :

```
service / resource   ← reçoit la requête (SOAP ou HTTP), ne contient aucune règle
       ↓
metier               ← règles : validations, droits, transactions, notifications
       ↓
dao                  ← accès aux données : XPath (SOAP) ou JDBC (REST)
       ↓
model                ← objets métier (convertis en XML par JAXB ou en JSON par Jackson)
```

Exemple : « un passager ne peut pas réserver son propre trajet » est écrit **une seule fois**, dans `DemandeMetier`. La ressource REST ne fait que transmettre.

## 4. Communication entre les services

1. Le **navigateur** appelle l'**API REST** avec `fetch()` : requêtes HTTP, corps en JSON, jeton dans l'en-tête `Authorization: Bearer …`.
2. L'**API REST** lit et écrit dans **MySQL** avec JDBC (requêtes préparées, transactions).
3. Quand elle a besoin de l'université (inscription) ou d'un prix (publication d'un trajet), l'**API REST devient cliente SOAP** : elle appelle une méthode Java du **proxy** généré par `wsimport`, et le proxy envoie une enveloppe SOAP (XML) sur HTTP au port 8081.
4. Le **service SOAP** interroge son fichier XML avec **XPath** et renvoie un objet converti en XML par **JAXB**, ou une **SOAP Fault**.
5. Le service REST traduit la SOAP Fault en erreur HTTP compréhensible par le navigateur (`404`, `403`, ou `503` si le serveur SOAP est arrêté).

Le service REST joue donc le rôle de **passerelle** : le navigateur parle JSON, l'université parle SOAP. C'est l'**interopérabilité**.

**Tolérance aux pannes :** si le service Tarification est arrêté, la publication d'un trajet fonctionne quand même (sans prix conseillé). Si le registre est arrêté, l'inscription renvoie un `503` clair au lieu d'un plantage.

**Messagerie et notifications sans WebSocket :** l'interface appelle `GET /api/notifications/compteur` toutes les 8 secondes et `GET /api/demandes/{id}/messages?apres=<dernierId>` toutes les 3 secondes dans une conversation ouverte. Le paramètre `apres` évite de retélécharger les anciens messages.

## 5. Cycle de vie du service SOAP (A3)

| Étape | Où le montrer |
|---|---|
| 1. Exposition par annotations | `RegistreUniversiteService` : `@WebService(serviceName, portName, targetNamespace)`, `@WebMethod(operationName)`, `@WebParam(name)`, `@WebResult` |
| 2. Publication | `ServeurSoap` : `Endpoint.publish("http://localhost:8081/universite", new RegistreUniversiteService())` |
| 3. Contrat WSDL et XSD générés | http://localhost:8081/universite?wsdl et `?xsd=1` (types `etudiantUniversite`, `faultInfo`…) |
| 4. Génération du proxy client | `uniride-rest/pom.xml` : plugin `jaxws-maven-plugin`, goal `wsimport` → classes `RegistreUniversiteService_Service` (fabrique) et `RegistreUniversiteService` (interface du proxy) |
| 5. Consommation | `RegistreClient.verifierEtudiant()` (utilisé par l'inscription) et `DemoClientSoap` (console) |
| 6. Tests | SoapUI avec les requêtes de `tests/soapui/` |
| 7. Gestion des erreurs | Exceptions `@WebFault` + bean `FaultInfo` → balise `<detail>` de la SOAP Fault, avec un code (`ETUDIANT_INCONNU`, `STATUT_DIPLOME`, `EMAIL_DIFFERENT`, `VILLE_INCONNUE`…) |
| 8. Échange d'objets JAXB | `EtudiantUniversite`, `Etablissement`, `Ville`, `PrixConseille` (`@XmlRootElement`, `@XmlType(propOrder)`, `@XmlAccessorType`) |

## 6. Bonnes pratiques REST (B1, B2)

- **URI = ressources** (noms, pas de verbes) : `/trajets/5/demandes`, `/demandes/12/messages`.
- **Verbes HTTP** : `GET` lit, `POST` crée, `PUT` modifie, `DELETE` supprime.
- **Codes de statut** : `201 Created` + en-tête `Location`, `204 No Content`, `400`, `401`, `403`, `404`, `405`, `409 Conflict`, `503`.
- **Négociation de contenu** : `GET /api/trajets` renvoie du JSON, ou du XML avec `Accept: application/xml` (même ressource, deux représentations).
- **Cohérence des données** :
  - validation de toutes les entrées (formats, longueurs, dates futures, bornes) ;
  - contraintes MySQL (`FOREIGN KEY … ON DELETE CASCADE`, `UNIQUE(trajet_id, passager_id)`, `CHECK (places_disponibles BETWEEN 0 AND places_total)`) ;
  - **transactions** avec `SELECT … FOR UPDATE` pour l'acceptation (deux acceptations simultanées ne peuvent pas « vendre » la même place) ;
  - places rendues automatiquement quand une réservation est annulée ou qu'un compte est supprimé ;
  - trajet complet → les demandes en attente sont refusées automatiquement ;
  - `DELETE` d'un trajet : suppression réelle s'il n'a aucune demande, sinon passage en `ANNULE` (on garde l'historique) avec notification des passagers.

## 7. Services web et applications réparties (B6)

Une **application répartie** est formée de composants qui s'exécutent sur **des machines différentes** et communiquent par le réseau. UniRide en compte trois (navigateur, Tomcat, serveur SOAP), plus MySQL. La démo « deux machines » du README le montre concrètement.

### Où trouve-t-on chaque notion dans UniRide ?

| Notion du cours | Dans UniRide |
|---|---|
| **Service** | `RegistreUniversiteService`, `TarificationService` (SOAP) ; l'API UniRide (REST) |
| **Contrat** | WSDL + XSD générés (SOAP) ; liste des URI, verbes et formats JSON (REST, documentée dans le README) |
| **Proxy / stub (côté client)** | Classes générées par `wsimport` dans `uniride-rest` (`RegistreUniversiteService` + `RegistreUniversiteService_Service`) : appeler une méthode Java envoie une requête SOAP |
| **Skeleton (côté serveur)** | Le runtime JAX-WS derrière `Endpoint.publish()` : il reçoit l'enveloppe SOAP, la désérialise (JAXB) et appelle la méthode Java du service |
| **Sérialisation (marshalling)** | JAXB : objet Java ↔ XML (SOAP) ; Jackson : objet Java ↔ JSON (REST) |
| **Ressource REST** | `/trajets/{id}`, `/demandes/{id}`, `/notifications/{id}`… identifiées par une URI |
| **Transport** | HTTP pour SOAP et pour REST |
| **Annuaire / localisation** | URL du service dans `uniride.properties` (adresse injectée dans le proxy avec `BindingProvider.ENDPOINT_ADDRESS_PROPERTY`) |

### Comparaison avec les middlewares étudiés

| Critère | Java RMI | CORBA | Services web SOAP | REST |
|---|---|---|---|---|
| Langages | Java uniquement | Multi-langages (via IDL) | Multi-langages | Multi-langages |
| Contrat | Interface Java `Remote` | IDL | **WSDL** (XML) | URI + formats (JSON/XML) |
| Proxy / squelette | Stub / Skeleton (`rmic`) | Stub / Skeleton (compilateur IDL) | Proxy `wsimport` / runtime JAX-WS | Pas de proxy obligatoire (`fetch`) |
| Format des messages | Sérialisation Java binaire | IIOP binaire | XML (enveloppe SOAP) | JSON ou XML |
| Transport | JRMP, ports spécifiques | IIOP, ORB | HTTP (port 80/8081, passe les pare-feux) | HTTP |
| Couplage | Fort | Fort | Faible | Très faible |

**Conclusion :** RMI et CORBA résolvent le même problème (appeler un objet distant comme un objet local, grâce au proxy et au squelette). Mais RMI impose Java des deux côtés et CORBA demande un ORB lourd. Les services web gardent l'idée du **proxy** et du **contrat**, en s'appuyant sur des standards ouverts (HTTP, XML, JSON). C'est ce qui permet à l'université (SOAP), au serveur UniRide (Java) et au navigateur (JavaScript) de coopérer.

## 8. Diagrammes UML

| Diagramme | Fichier |
|---|---|
| Cas d'utilisation | `uml/1-cas-utilisation.png` |
| Classes | `uml/2-classes.png` |
| Séquence : inscription avec SOAP | `uml/3-sequence-inscription.png` |
| Séquence : demande et acceptation | `uml/4-sequence-acceptation.png` |
| États d'une demande | `uml/5-etats-demande.png` |
| Déploiement | `uml/6-deploiement.png` |

Les sources `.puml` peuvent être modifiées avec PlantUML (plugin IntelliJ « PlantUML Integration » ou site plantuml.com).
