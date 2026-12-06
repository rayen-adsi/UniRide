package tn.fss.uniride.soap.dao;

import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.InputStream;
import java.net.URL;

/**
 * Outils JAXP : validation d'un document XML par son schéma XSD, puis chargement en DOM.
 */
public final class XmlUtil {

    private XmlUtil() { }

    /**
     * 1) Valide le fichier XML avec le XSD (structure + valeurs + clés).
     * 2) Charge le XML en mémoire sous forme d'arbre DOM, prêt à être interrogé avec XPath.
     * Si le XML est invalide, une exception est levée : le serveur refuse de démarrer.
     */
    public static Document chargerEtValider(String cheminXml, String cheminXsd) {
        URL xml = XmlUtil.class.getClassLoader().getResource(cheminXml);
        URL xsd = XmlUtil.class.getClassLoader().getResource(cheminXsd);
        if (xml == null || xsd == null) {
            throw new IllegalStateException("Fichier introuvable : " + cheminXml + " ou " + cheminXsd);
        }
        try {
            // --- Étape 1 : validation XSD ---
            SchemaFactory sf = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            Schema schema = sf.newSchema(xsd);
            Validator validator = schema.newValidator();
            try (InputStream in = xml.openStream()) {
                validator.validate(new StreamSource(in));
            }
            System.out.println("  [XSD] " + cheminXml + " est VALIDE selon " + cheminXsd);

            // --- Étape 2 : chargement DOM ---
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            dbf.setNamespaceAware(true);
            dbf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            DocumentBuilder db = dbf.newDocumentBuilder();
            try (InputStream in = xml.openStream()) {
                return db.parse(in);
            }
        } catch (SAXException e) {
            throw new IllegalStateException("[XSD] " + cheminXml + " est INVALIDE : " + e.getMessage(), e);
        } catch (Exception e) {
            throw new IllegalStateException("Erreur de chargement de " + cheminXml + " : " + e.getMessage(), e);
        }
    }
}
