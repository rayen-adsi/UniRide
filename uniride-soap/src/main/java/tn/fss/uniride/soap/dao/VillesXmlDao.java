package tn.fss.uniride.soap.dao;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import tn.fss.uniride.soap.model.Ville;

import javax.xml.namespace.QName;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** DAO du référentiel villes.xml (villes, points de rendez-vous, distances, paramètres). */
public class VillesXmlDao {

    private final Document document;

    public VillesXmlDao() {
        this.document = XmlUtil.chargerEtValider("xml/villes.xml", "xml/villes.xsd");
    }

    /** XPath : /referentiel/villes/ville  (triées par nom côté Java) */
    public synchronized List<Ville> listerVilles() {
        NodeList noeuds = (NodeList) evaluer("/referentiel/villes/ville", Map.of(), XPathConstants.NODESET);
        List<Ville> villes = new ArrayList<>();
        for (int i = 0; i < noeuds.getLength(); i++) {
            villes.add(versVille((Element) noeuds.item(i)));
        }
        return villes;
    }

    /** XPath : //ville[nom=$nom]  (recherche par nom, ex. "Sfax") */
    public synchronized Ville trouverParNom(String nom) {
        Element e = (Element) evaluer("//ville[translate(nom,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')=$nom]",
                Map.of("nom", nom.toLowerCase()), XPathConstants.NODE);
        return e == null ? null : versVille(e);
    }

    /**
     * XPath : distance connue dans un sens OU dans l'autre.
     * //distance[(@de=$a and @vers=$b) or (@de=$b and @vers=$a)]/@km
     * @return la distance en km, ou -1 si elle n'est pas dans le fichier
     */
    public synchronized int distanceConnue(String codeA, String codeB) {
        String km = (String) evaluer("//distance[(@de=$a and @vers=$b) or (@de=$b and @vers=$a)]/@km",
                Map.of("a", codeA, "b", codeB), XPathConstants.STRING);
        return km == null || km.isBlank() ? -1 : Integer.parseInt(km);
    }

    /** XPath : /referentiel/parametres/{nom} */
    public synchronized double parametre(String nom) {
        Double v = (Double) evaluer("number(/referentiel/parametres/" + nom + ")", Map.of(), XPathConstants.NUMBER);
        return v;
    }

    // ------------------------------------------------------------------ outils

    private Object evaluer(String expression, Map<String, String> variables, QName type) {
        try {
            XPath xpath = XPathFactory.newInstance().newXPath();
            xpath.setXPathVariableResolver(n -> variables.get(n.getLocalPart()));
            return xpath.evaluate(expression, document, type);
        } catch (XPathExpressionException ex) {
            throw new IllegalStateException("Erreur XPath : " + expression, ex);
        }
    }

    private Ville versVille(Element e) {
        Ville v = new Ville();
        v.setCode(e.getAttribute("code"));
        v.setNom(e.getElementsByTagName("nom").item(0).getTextContent().trim());
        v.setLatitude(Double.parseDouble(e.getElementsByTagName("latitude").item(0).getTextContent().trim()));
        v.setLongitude(Double.parseDouble(e.getElementsByTagName("longitude").item(0).getTextContent().trim()));
        NodeList rdv = e.getElementsByTagName("pointRdv");
        for (int i = 0; i < rdv.getLength(); i++) {
            v.getPointsRdv().add(rdv.item(i).getTextContent().trim());
        }
        return v;
    }
}
