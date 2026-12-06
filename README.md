# 🚗 UniRide — Covoiturage entre étudiants vérifiés

Mini-projet **Architecture SOA et Services Web** (LSI3, FSS 2026-2027).

UniRide met en relation les étudiants qui ont une voiture (**conducteurs**) avec ceux qui cherchent un trajet (**passagers**) pour aller à la fac ou rentrer le week-end. Chaque compte est **vérifié auprès du registre de l'université** par un service SOAP.

| Technologie du cours | Où dans UniRide |
|---|---|
| XML + XSD + XPath | `uniride-soap/src/main/resources/xml/` : registre de l'université et référentiel des villes, validés au démarrage et interrogés avec XPath |
| SOAP (Jakarta XML Web Services + JAXB) | `uniride-soap` : 2 services publiés avec `Endpoint.publish()` (RegistreUniversite, Tarification), SOAP Faults |
| Client SOAP (proxy wsimport) | `uniride-rest` : le service REST consomme les services SOAP via le proxy généré depuis le WSDL |
| REST (JAX-RS / Jersey) + MySQL | `uniride-rest` : 31 endpoints, CRUD complet, codes HTTP, JSON (et XML pour `GET /trajets`) |
| Interface graphique | Application web HTML/CSS/JS servie par Tomcat (`uniride-rest/src/main/webapp`) |

---

## 1. Prérequis

- **Java 17** ou plus, **Maven**, **IntelliJ IDEA**
- **MySQL 8** (ou MariaDB)
- **Apache Tomcat 10.1**
- SoapUI et Postman pour les tests

## 2. Installation, étape par étape

### Étape 1 : créer la base de données

```bash
mysql -u root -p < database/uniride.sql
```

Le script crée la base `uniride`, les 6 tables et un jeu de données de test (6 étudiants, 7 trajets, des demandes, des messages et des notifications).

### Étape 2 : régler l'accès MySQL

Ouvre `uniride-rest/src/main/resources/uniride.properties` et mets ton mot de passe MySQL :

```properties
db.user=root
db.password=TON_MOT_DE_PASSE
```

### Étape 3 : lancer les services SOAP (à faire en premier)

```bash
cd uniride-soap
mvn compile exec:java
```

Dans IntelliJ : ouvrir `uniride-soap` puis exécuter `ServeurSoap.main()`.

Vérifie le contrat dans le navigateur :
- http://localhost:8081/universite?wsdl (et le XSD généré : `?xsd=1`)
- http://localhost:8081/tarification?wsdl

### Étape 4 : déployer le service REST et l'interface sur Tomcat

```bash
cd uniride-rest
mvn clean package          # wsimport génère le proxy SOAP, puis le fichier target/uniride.war est créé
```

Copie `target/uniride.war` dans le dossier `webapps/` de Tomcat, puis démarre Tomcat.
Dans IntelliJ, tu peux aussi créer une configuration **Tomcat Server > Local** avec l'artefact `uniride:war exploded` et le contexte `/uniride`.

### Étape 5 : ouvrir l'application

👉 **http://localhost:8080/uniride/**

L'API REST est disponible sous http://localhost:8080/uniride/api/... (par exemple `/api/trajets`).

---

## 3. Comptes de démonstration

Mot de passe de tous les comptes : **`uniride123`**

| Étudiant | Email | Rôle |
|---|---|---|
| Yasmine Ben Salah | yasmine.bensalah@fss.usf.tn | conductrice (trajets « entre étudiantes ») |
| Ahmed Trabelsi | ahmed.trabelsi@fss.usf.tn | conducteur |
| Omar Kammoun | omar.kammoun@enis.tn | conducteur |
| Mariem Gargouri | mariem.gargouri@fss.usf.tn | passagère |
| Rania Chaabane | rania.chaabane@fsegs.usf.tn | passagère |
| Skander Ellouze | skander.ellouze@isims.usf.tn | passager |

**Pour tester l'inscription** (étudiants présents dans le registre XML mais pas encore sur UniRide) :
`20230007` / nour.hammami@fss.usf.tn · `20240008` / fedi.jemli@enetcom.usf.tn · `20230014` / lina.charfi@enis.tn

**Pour provoquer une SOAP Fault** : `20190010` / karim.feki@enis.tn (diplômé) · `20230011` / aziz.sellami@fsegs.usf.tn (suspendu) · `99999999` (inconnu)

Les boutons « comptes de démo » des pages Connexion et Inscription remplissent ces valeurs automatiquement.

---

## 4. Structure du dépôt

```
UniRide/
├── database/uniride.sql            script MySQL + jeu de données de test
├── uniride-soap/                   PROJET 1 : services SOAP (jar)
│   └── src/main/
│       ├── java/tn/fss/uniride/soap/
│       │   ├── model/       EtudiantUniversite, Etablissement, Ville, PrixConseille (JAXB)
│       │   ├── dao/         XmlUtil (validation XSD), RegistreXmlDao, VillesXmlDao (XPath)
│       │   ├── metier/      RegistreMetier, TarificationMetier (règles)
│       │   ├── service/     RegistreUniversiteService, TarificationService (@WebService)
│       │   ├── exception/   FaultInfo + exceptions @WebFault (SOAP Faults)
│       │   ├── serveur/     ServeurSoap (Endpoint.publish)
│       │   └── demo/        DemoXPath (démo de la partie A1)
│       └── resources/xml/   universite.xml/.xsd, villes.xml/.xsd
├── uniride-rest/                   PROJET 2 : service REST + interface (war)
│   └── src/main/
│       ├── java/tn/fss/uniride/
│       │   ├── config/      UniRideApplication (@ApplicationPath("/api")), JacksonConfig
│       │   ├── model/       Etudiant, Trajet, Demande, Message, Notification...
│       │   ├── dto/         objets des requêtes/réponses JSON
│       │   ├── dao/         accès JDBC (requêtes préparées)
│       │   ├── metier/      règles métier + transactions
│       │   ├── resource/    ressources JAX-RS (@Path, @GET, @POST...)
│       │   ├── filter/      AuthFilter (jeton Bearer), CorsFilter
│       │   ├── exception/   MetierException + ExceptionMapper (erreurs JSON)
│       │   ├── service/soap/ RegistreClient, TarificationClient (utilisent le proxy), DemoClientSoap
│       │   └── util/        ConnexionBD, Transaction, MotDePasseUtil, Verif, Config
│       ├── resources/wsdl/  copie des contrats WSDL/XSD utilisée par wsimport
│       └── webapp/          index.html, css/style.css, js/ (api, ui, pages, app)
├── tests/
│   ├── postman/UniRide.postman_collection.json   38 requêtes avec assertions
│   └── soapui/                                   7 requêtes SOAP (succès et SOAP Faults)
└── docs/
    ├── ARCHITECTURE.md      architecture SOA, choix techniques, lien avec les applications réparties
    ├── uml/                 6 diagrammes (sources PlantUML + images PNG)
    ├── PLAN-VIDEO.md        déroulé conseillé pour la vidéo
    └── FICHE-FEEDBACK.md    fiche d'évaluation par les pairs
```

## 5. Endpoints REST

| Verbe | URI | Rôle | Codes |
|---|---|---|---|
| POST | `/api/auth/inscription` | inscription (vérification SOAP) | 201, 400, 403, 404, 409, 503 |
| POST | `/api/auth/connexion` | connexion, renvoie un jeton | 200, 401 |
| POST | `/api/auth/deconnexion` | déconnexion | 204 |
| GET | `/api/auth/moi` | étudiant connecté | 200, 401 |
| GET / PUT / DELETE | `/api/etudiants/moi` (+ `/stats`) | profil, statistiques, suppression du compte | 200, 204, 400 |
| GET | `/api/etudiants/{id}` | profil public | 200, 404 |
| GET | `/api/referentiel/villes`, `/etablissements`, `/prix` | données des services SOAP | 200, 400, 503 |
| GET | `/api/trajets?depart=&destination=&date=&prixMax=&entreEtudiantes=` | recherche (JSON **ou XML**) | 200, 400 |
| GET | `/api/trajets/mes` | trajets du conducteur | 200 |
| GET | `/api/trajets/{id}` | détail | 200, 404 |
| POST | `/api/trajets` | publier | 201 + `Location`, 400, 403 |
| PUT | `/api/trajets/{id}` | modifier | 200, 400, 403, 404, 409 |
| DELETE | `/api/trajets/{id}` | supprimer (ou annuler s'il a des demandes) | 200, 403, 404, 409 |
| GET / POST | `/api/trajets/{id}/demandes` | demandes reçues / demander une place | 200, 201, 403, 409 |
| GET | `/api/demandes/mes` | demandes du passager | 200 |
| GET / PUT / DELETE | `/api/demandes/{id}` | détail / accepter ou refuser / annuler | 200, 400, 403, 404, 409 |
| GET / POST | `/api/demandes/{id}/messages?apres=` | messagerie (actualisation périodique) | 200, 201, 403, 409 |
| GET | `/api/conversations` | liste des conversations | 200 |
| GET | `/api/notifications?nonLues=` · `/compteur` | notifications | 200 |
| PUT / DELETE | `/api/notifications/{id}` · PUT `/lues` | marquer lue / supprimer / tout lire | 204, 200, 404 |

Toutes les erreurs ont le même format : `{ "status": 409, "message": "Ce trajet est complet.", "date": "..." }`.

## 6. Tests

- **Postman** : importer `tests/postman/UniRide.postman_collection.json`, réinitialiser la base, puis *Run collection*.
- **SoapUI** : *New SOAP Project* avec `http://localhost:8081/universite?wsdl`, puis coller les requêtes de `tests/soapui/`.
- **Démo XPath (A1)** : `cd uniride-soap && mvn compile exec:java -Dexec.mainClass=tn.fss.uniride.soap.demo.DemoXPath`
- **Démo client SOAP (A3)** : `cd uniride-rest && mvn compile exec:java` (le serveur SOAP doit tourner)

## 7. Démo « deux machines » (application répartie)

Sur le PC A : `mvn compile exec:java -Duniride.soap.host=0.0.0.0` (dans `uniride-soap`).
Sur le PC B : dans `uniride.properties`, remplacer `localhost` par l'adresse IP du PC A dans `soap.universite.url` et `soap.tarification.url`, puis redéployer.
L'inscription sur le PC B interroge alors le registre situé sur le PC A.

## 8. Problèmes fréquents

| Symptôme | Solution |
|---|---|
| « Le service de l'université (SOAP) est indisponible » (503) | lancer `uniride-soap` avant de s'inscrire |
| « Erreur de base de données » (500) | vérifier que MySQL est démarré et le mot de passe dans `uniride.properties` |
| Erreur `wsimport` au `mvn package` | vérifier que `src/main/resources/wsdl/` contient les 4 fichiers |
| Page blanche | ouvrir **http://localhost:8080/uniride/** (pas le fichier `index.html` directement) |
| Les contrats SOAP ont changé | relancer `uniride-soap`, puis enregistrer `?wsdl` et `?xsd=1` dans `resources/wsdl/` |
