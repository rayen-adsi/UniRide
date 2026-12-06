# Tests SoapUI

1. Lancer `uniride-soap` (`mvn compile exec:java`).
2. Dans SoapUI : **File > New SOAP Project**
   - Initial WSDL : `http://localhost:8081/universite?wsdl` → projet « RegistreUniversite »
   - Refaire avec `http://localhost:8081/tarification?wsdl` → projet « Tarification »
3. SoapUI crée une requête par opération. Coller le contenu des fichiers ci-dessous et cliquer sur ▶.

| Fichier | Opération | Résultat attendu |
|---|---|---|
| `01_verifierEtudiant_OK.xml` | verifierEtudiant | réponse avec `<etudiant>` (Nour Hammami, FSS) |
| `02_verifierEtudiant_Fault_inconnu.xml` | verifierEtudiant | **SOAP Fault** `EtudiantInconnuFault`, code `ETUDIANT_INCONNU` |
| `03_verifierEtudiant_Fault_diplome.xml` | verifierEtudiant | **SOAP Fault** `VerificationEchoueeFault`, code `STATUT_DIPLOME` |
| `04_listerEtablissements.xml` | listerEtablissements | 5 établissements avec leur nombre d'inscrits (XPath `count()`) |
| `05_calculerPrixConseille_OK.xml` | calculerPrixConseille | Sfax → Tunis : 270 km, 12 DT par place |
| `06_calculerPrixConseille_Fault_ville.xml` | calculerPrixConseille | **SOAP Fault** `VilleInconnueFault` |
| `07_listerVilles.xml` | listerVilles | 17 villes avec leurs points de rendez-vous |

Une SOAP Fault est renvoyée avec le code HTTP **500**, c'est le comportement normal défini par la norme SOAP 1.1.

**Assertions conseillées** (onglet *Assertions*) : `SOAP Response`, `Not SOAP Fault` pour 01/04/05/07, `SOAP Fault` pour 02/03/06, et `Contains` (`Hammami`, `STATUT_DIPLOME`…).
