package tn.fss.uniride.soap.service;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import tn.fss.uniride.soap.exception.EtudiantInconnuException;
import tn.fss.uniride.soap.exception.VerificationEchoueeException;
import tn.fss.uniride.soap.dao.RegistreXmlDao;
import tn.fss.uniride.soap.metier.RegistreMetier;
import tn.fss.uniride.soap.model.Etablissement;
import tn.fss.uniride.soap.model.EtudiantUniversite;

import java.util.List;

/**
 * SERVICE SOAP n°1 : Registre officiel de l'université.
 *
 * Il simule le système d'information de l'Université de Sfax. UniRide l'appelle
 * à l'inscription pour garantir que seuls de vrais étudiants inscrits utilisent l'application.
 *
 * Les annotations décrivent le contrat : JAX-WS génère automatiquement le WSDL et le XSD.
 */
@WebService(
        serviceName = "RegistreUniversiteService",
        portName = "RegistreUniversitePort",
        targetNamespace = "http://universite.soap.uniride.fss.tn/")
public class RegistreUniversiteService {

    private final RegistreMetier metier;

    /** Constructeur public sans argument (exigé par JAX-WS) : on assemble DAO -> métier. */
    public RegistreUniversiteService() {
        this.metier = new RegistreMetier(new RegistreXmlDao());
    }

    @WebMethod(operationName = "verifierEtudiant")
    @WebResult(name = "etudiant")
    public EtudiantUniversite verifierEtudiant(
            @WebParam(name = "numInscription") String numInscription,
            @WebParam(name = "email") String email)
            throws EtudiantInconnuException, VerificationEchoueeException {
        System.out.println("  [SOAP] verifierEtudiant(" + numInscription + ", " + email + ")");
        return metier.verifierEtudiant(numInscription, email);
    }

    @WebMethod(operationName = "listerEtablissements")
    @WebResult(name = "etablissement")
    public List<Etablissement> listerEtablissements() {
        System.out.println("  [SOAP] listerEtablissements()");
        return metier.listerEtablissements();
    }
}
