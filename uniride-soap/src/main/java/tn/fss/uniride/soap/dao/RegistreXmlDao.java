package tn.fss.uniride.soap.dao;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import tn.fss.uniride.soap.model.Etablissement;
import tn.fss.uniride.soap.model.EtudiantUniversite;

import javax.xml.namespace.QName;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * DAO du registre universitaire : toutes les lectures se font avec des requêtes XPath
 * sur le document universite.xml (chargé et validé au démarrage).
 *
 * Les valeurs saisies par l'utilisateur sont passées comme VARIABLES XPath ($num, $code)
 * et non concaténées dans la requête : cela évite l'injection XPath.
 */
public class RegistreXmlDao {

    private final Document document;

    public RegistreXmlDao() {
        this.document = XmlUtil.chargerEtValider("xml/universite.xml", "xml/universite.xsd");
    }

    /** XPath : //etudiant[numInscription=$num] */
    public synchronized EtudiantUniversite trouverParNumInscription(String numInscription) {
        Element e = (Element) evaluer("//etudiant[numInscription=$num]",
                Map.of("num", numInscription), XPathConstants.NODE);
        return e == null ? null : versEtudiant(e);
    }

    /** XPath : /universite/etablissements/etablissement */
    public synchronized List<Etablissement> listerEtablissements() {
        NodeList noeuds = (NodeList) evaluer("/universite/etablissements/etablissement",
                Map.of(), XPathConstants.NODESET);
        List<Etablissement> liste = new ArrayList<>();
        for (int i = 0; i < noeuds.getLength(); i++) {
            Element e = (Element) noeuds.item(i);
            Etablissement et = new Etablissement();
            et.setCode(e.getAttribute("code"));
            et.setNom(texte(e, "nom"));
            et.setVille(texte(e, "ville"));
            et.setDomaineEmail(texte(e, "domaineEmail"));
            et.setNombreEtudiants(compterEtudiantsInscrits(et.getCode()));
            liste.add(et);
        }
        return liste;
    }

    /** XPath : count(//etudiant[@etablissement=$code and statut='INSCRIT']) */
    public synchronized int compterEtudiantsInscrits(String codeEtablissement) {
        Double n = (Double) evaluer("count(//etudiant[@etablissement=$code and statut='INSCRIT'])",
                Map.of("code", codeEtablissement), XPathConstants.NUMBER);
        return n.intValue();
    }

    /** XPath : //etablissement[@code=$code]/domaineEmail */
    public synchronized String domaineEmail(String codeEtablissement) {
        return (String) evaluer("//etablissement[@code=$code]/domaineEmail",
                Map.of("code", codeEtablissement), XPathConstants.STRING);
    }

    // ------------------------------------------------------------------ outils

    private Object evaluer(String expression, Map<String, String> variables, QName typeResultat) {
        try {
            XPath xpath = XPathFactory.newInstance().newXPath();
            xpath.setXPathVariableResolver(nom -> variables.get(nom.getLocalPart()));
            return xpath.evaluate(expression, document, typeResultat);
        } catch (XPathExpressionException ex) {
            throw new IllegalStateException("Erreur XPath : " + expression, ex);
        }
    }

    private EtudiantUniversite versEtudiant(Element e) {
        EtudiantUniversite et = new EtudiantUniversite();
        et.setNumInscription(texte(e, "numInscription"));
        et.setNom(texte(e, "nom"));
        et.setPrenom(texte(e, "prenom"));
        et.setEmail(texte(e, "email"));
        et.setGenre(texte(e, "genre"));
        et.setNiveau(texte(e, "niveau"));
        et.setFiliere(texte(e, "filiere"));
        et.setStatut(texte(e, "statut"));
        String code = e.getAttribute("etablissement");
        et.setCodeEtablissement(code);
        et.setNomEtablissement((String) evaluer("//etablissement[@code=$code]/nom",
                Map.of("code", code), XPathConstants.STRING));
        return et;
    }

    private static String texte(Element parent, String balise) {
        NodeList l = parent.getElementsByTagName(balise);
        return l.getLength() == 0 ? null : l.item(0).getTextContent().trim();
    }
}
