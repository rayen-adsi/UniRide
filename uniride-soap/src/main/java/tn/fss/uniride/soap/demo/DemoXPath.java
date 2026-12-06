package tn.fss.uniride.soap.demo;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import tn.fss.uniride.soap.dao.XmlUtil;

import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;

/**
 * Démonstration de la partie A1 : validation XSD + requêtes XPath sur les fichiers du projet.
 * Lancement : mvn compile exec:java -Dexec.mainClass=tn.fss.uniride.soap.demo.DemoXPath
 */
public class DemoXPath {

    public static void main(String[] args) throws Exception {
        System.out.println("=== 1. Validation XSD ===");
        Document univ = XmlUtil.chargerEtValider("xml/universite.xml", "xml/universite.xsd");
        Document villes = XmlUtil.chargerEtValider("xml/villes.xml", "xml/villes.xsd");

        XPath xp = XPathFactory.newInstance().newXPath();

        System.out.println("\n=== 2. Requêtes XPath sur universite.xml ===");
        afficherListe(xp, univ, "Noms des établissements",
                "/universite/etablissements/etablissement/nom");
        afficherValeur(xp, univ, "Étudiant 20230001",
                "concat(//etudiant[numInscription='20230001']/prenom, ' ', //etudiant[numInscription='20230001']/nom)");
        afficherValeur(xp, univ, "Nombre total d'étudiants", "count(//etudiant)");
        afficherValeur(xp, univ, "Étudiants inscrits à la FSS",
                "count(//etudiant[@etablissement='FSS' and statut='INSCRIT'])");
        afficherListe(xp, univ, "Étudiantes (genre F) inscrites", "//etudiant[genre='F' and statut='INSCRIT']/email");
        afficherListe(xp, univ, "Étudiants en L3", "//etudiant[niveau='L3']/prenom");
        afficherListe(xp, univ, "Étudiants NON autorisés (statut différent de INSCRIT)",
                "//etudiant[statut!='INSCRIT']/numInscription");
        afficherValeur(xp, univ, "Établissement de l'étudiant 20220004",
                "//etablissement[@code=//etudiant[numInscription='20220004']/@etablissement]/nom");

        System.out.println("\n=== 3. Requêtes XPath sur villes.xml ===");
        afficherValeur(xp, villes, "Nombre de villes", "count(//ville)");
        afficherListe(xp, villes, "Points de rendez-vous à Sfax", "//ville[nom='Sfax']/pointRdv");
        afficherValeur(xp, villes, "Distance Sfax -> Tunis (km)",
                "//distance[(@de='SFX' and @vers='TUN') or (@de='TUN' and @vers='SFX')]/@km");
        afficherListe(xp, villes, "Villes à moins de 40 km de Sfax",
                "//ville[@code=//distance[@de='SFX' and @km < 40]/@vers]/nom");
        afficherValeur(xp, villes, "Prix du carburant (DT/L)", "/referentiel/parametres/prixCarburantLitre");
    }

    private static void afficherValeur(XPath xp, Document doc, String titre, String expr) throws Exception {
        System.out.println("- " + titre + "\n    XPath : " + expr + "\n    => " + xp.evaluate(expr, doc));
    }

    private static void afficherListe(XPath xp, Document doc, String titre, String expr) throws Exception {
        NodeList l = (NodeList) xp.evaluate(expr, doc, XPathConstants.NODESET);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < l.getLength(); i++) {
            sb.append(i == 0 ? "" : ", ").append(l.item(i).getTextContent().trim());
        }
        System.out.println("- " + titre + "\n    XPath : " + expr + "\n    => " + sb);
    }
}
