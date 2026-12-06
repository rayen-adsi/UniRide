package tn.fss.uniride.soap.service;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import tn.fss.uniride.soap.exception.VilleInconnueException;
import tn.fss.uniride.soap.dao.VillesXmlDao;
import tn.fss.uniride.soap.metier.TarificationMetier;
import tn.fss.uniride.soap.model.PrixConseille;
import tn.fss.uniride.soap.model.Ville;

import java.util.List;

/**
 * SERVICE SOAP n°2 : Tarification.
 * Calcule un prix conseillé par place à partir de la distance (villes.xml)
 * et fournit le référentiel des villes et des points de rendez-vous.
 */
@WebService(
        serviceName = "TarificationService",
        portName = "TarificationPort",
        targetNamespace = "http://tarification.soap.uniride.fss.tn/")
public class TarificationService {

    private final TarificationMetier metier;

    /** Constructeur public sans argument (exigé par JAX-WS) : on assemble DAO -> métier. */
    public TarificationService() {
        this.metier = new TarificationMetier(new VillesXmlDao());
    }

    @WebMethod(operationName = "calculerPrixConseille")
    @WebResult(name = "prix")
    public PrixConseille calculerPrixConseille(
            @WebParam(name = "villeDepart") String villeDepart,
            @WebParam(name = "destination") String destination,
            @WebParam(name = "nbPlaces") int nbPlaces) throws VilleInconnueException {
        System.out.println("  [SOAP] calculerPrixConseille(" + villeDepart + " -> " + destination + ", " + nbPlaces + ")");
        return metier.calculerPrixConseille(villeDepart, destination, nbPlaces);
    }

    @WebMethod(operationName = "listerVilles")
    @WebResult(name = "ville")
    public List<Ville> listerVilles() {
        System.out.println("  [SOAP] listerVilles()");
        return metier.listerVilles();
    }
}
