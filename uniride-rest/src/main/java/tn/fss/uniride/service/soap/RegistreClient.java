package tn.fss.uniride.service.soap;

import jakarta.xml.ws.BindingProvider;
import jakarta.xml.ws.WebServiceException;
import tn.fss.uniride.exception.MetierException;
import tn.fss.uniride.soapclient.universite.Etablissement;
import tn.fss.uniride.soapclient.universite.EtudiantInconnuException;
import tn.fss.uniride.soapclient.universite.EtudiantUniversite;
import tn.fss.uniride.soapclient.universite.RegistreUniversiteService;
import tn.fss.uniride.soapclient.universite.RegistreUniversiteService_Service;
import tn.fss.uniride.soapclient.universite.VerificationEchoueeException;
import tn.fss.uniride.util.Config;

import java.net.URL;
import java.util.List;
import java.util.Map;

/**
 * CLIENT SOAP du service RegistreUniversite.
 *
 * Il utilise le PROXY (stub) généré par wsimport à partir du WSDL :
 *  - RegistreUniversiteService_Service : la "fabrique" du proxy (décrite par le <service> du WSDL)
 *  - RegistreUniversiteService         : l'interface du proxy (décrite par le <portType> du WSDL)
 * Appeler une méthode du proxy = envoyer une requête SOAP (XML) sur le réseau, sans écrire de XML soi-même.
 */
public final class RegistreClient {

    private static RegistreUniversiteService proxy;

    private RegistreClient() { }

    private static synchronized RegistreUniversiteService proxy() {
        if (proxy == null) {
            URL wsdl = RegistreClient.class.getResource("/wsdl/universite.wsdl");     // contrat local
            proxy = new RegistreUniversiteService_Service(wsdl).getRegistreUniversitePort();
            Map<String, Object> ctx = ((BindingProvider) proxy).getRequestContext();
            ctx.put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, Config.get("soap.universite.url")); // adresse réelle
            ctx.put("com.sun.xml.ws.connect.timeout", 3000);
            ctx.put("com.sun.xml.ws.request.timeout", 5000);
        }
        return proxy;
    }

    /**
     * Vérifie un étudiant auprès de l'université. Les SOAP Faults sont traduites en erreurs HTTP claires.
     */
    public static EtudiantUniversite verifierEtudiant(String numInscription, String email) {
        try {
            return proxy().verifierEtudiant(numInscription, email);
        } catch (EtudiantInconnuException e) {                 // SOAP Fault EtudiantInconnuFault
            throw MetierException.notFound(e.getFaultInfo().getMessage());
        } catch (VerificationEchoueeException e) {             // SOAP Fault VerificationEchoueeFault
            throw MetierException.forbidden(e.getFaultInfo().getMessage());
        } catch (WebServiceException e) {                      // serveur SOAP arrêté / injoignable
            reinitialiser();
            throw MetierException.unavailable(
                    "Le service de l'université (SOAP) est indisponible. Lance uniride-soap puis réessaie.");
        }
    }

    public static List<Etablissement> listerEtablissements() {
        try {
            return proxy().listerEtablissements();
        } catch (WebServiceException e) {
            reinitialiser();
            throw MetierException.unavailable("Le service de l'université (SOAP) est indisponible.");
        }
    }

    private static synchronized void reinitialiser() {
        proxy = null;
    }
}
