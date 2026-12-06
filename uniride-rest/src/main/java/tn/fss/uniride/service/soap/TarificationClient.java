package tn.fss.uniride.service.soap;

import jakarta.xml.ws.BindingProvider;
import jakarta.xml.ws.WebServiceException;
import tn.fss.uniride.exception.MetierException;
import tn.fss.uniride.soapclient.tarification.PrixConseille;
import tn.fss.uniride.soapclient.tarification.TarificationService;
import tn.fss.uniride.soapclient.tarification.TarificationService_Service;
import tn.fss.uniride.soapclient.tarification.Ville;
import tn.fss.uniride.soapclient.tarification.VilleInconnueException;
import tn.fss.uniride.util.Config;

import java.net.URL;
import java.util.List;
import java.util.Map;

/** CLIENT SOAP du service Tarification (via le proxy généré par wsimport). */
public final class TarificationClient {

    private static TarificationService proxy;
    private static List<Ville> villesEnCache;      // le référentiel change rarement : on le garde en mémoire

    private TarificationClient() { }

    private static synchronized TarificationService proxy() {
        if (proxy == null) {
            URL wsdl = TarificationClient.class.getResource("/wsdl/tarification.wsdl");
            proxy = new TarificationService_Service(wsdl).getTarificationPort();
            Map<String, Object> ctx = ((BindingProvider) proxy).getRequestContext();
            ctx.put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, Config.get("soap.tarification.url"));
            ctx.put("com.sun.xml.ws.connect.timeout", 3000);
            ctx.put("com.sun.xml.ws.request.timeout", 5000);
        }
        return proxy;
    }

    public static PrixConseille calculerPrix(String villeDepart, String destination, int nbPlaces) {
        try {
            return proxy().calculerPrixConseille(villeDepart, destination, nbPlaces);
        } catch (VilleInconnueException e) {                   // SOAP Fault VilleInconnueFault
            throw MetierException.badRequest(e.getFaultInfo().getMessage());
        } catch (WebServiceException e) {
            reinitialiser();
            throw MetierException.unavailable("Le service de tarification (SOAP) est indisponible.");
        }
    }

    /** Version "tolérante" : si le service SOAP est arrêté, on publie quand même le trajet sans prix conseillé. */
    public static PrixConseille calculerPrixSansErreur(String villeDepart, String destination, int nbPlaces) {
        try {
            return calculerPrix(villeDepart, destination, nbPlaces);
        } catch (MetierException e) {
            return null;
        }
    }

    public static synchronized List<Ville> listerVilles() {
        if (villesEnCache == null) {
            try {
                villesEnCache = proxy().listerVilles();
            } catch (WebServiceException e) {
                reinitialiser();
                throw MetierException.unavailable("Le service de tarification (SOAP) est indisponible.");
            }
        }
        return villesEnCache;
    }

    private static synchronized void reinitialiser() {
        proxy = null;
    }
}
