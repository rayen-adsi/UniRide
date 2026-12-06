package tn.fss.uniride.soap.serveur;

import jakarta.xml.ws.Endpoint;
import tn.fss.uniride.soap.service.RegistreUniversiteService;
import tn.fss.uniride.soap.service.TarificationService;

/**
 * Publication des deux services SOAP avec Endpoint.publish() (serveur HTTP intégré à JAX-WS).
 *
 * Lancement :  mvn compile exec:java
 * Pour la démo "deux machines" :  mvn compile exec:java -Duniride.soap.host=0.0.0.0
 */
public class ServeurSoap {

    public static void main(String[] args) {
        String host = System.getProperty("uniride.soap.host", "localhost");
        int port = Integer.parseInt(System.getProperty("uniride.soap.port", "8081"));
        String base = "http://" + host + ":" + port;

        System.out.println("=== UniRide - Démarrage des services SOAP ===");
        System.out.println("Chargement et validation des fichiers XML :");

        // Chaque service assemble ses couches : DAO (XML + XPath) -> métier -> service
        RegistreUniversiteService registre = new RegistreUniversiteService();
        TarificationService tarification = new TarificationService();

        Endpoint.publish(base + "/universite", registre);
        Endpoint.publish(base + "/tarification", tarification);

        String affiche = base.replace("0.0.0.0", "localhost");
        System.out.println();
        System.out.println("Services publiés :");
        System.out.println("  Registre université : " + affiche + "/universite?wsdl");
        System.out.println("    XSD généré        : " + affiche + "/universite?xsd=1");
        System.out.println("  Tarification        : " + affiche + "/tarification?wsdl");
        System.out.println("    XSD généré        : " + affiche + "/tarification?xsd=1");
        System.out.println();
        System.out.println("Serveur prêt. Ctrl+C pour arrêter.");
    }
}
