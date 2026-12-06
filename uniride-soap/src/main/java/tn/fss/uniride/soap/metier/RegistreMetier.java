package tn.fss.uniride.soap.metier;

import tn.fss.uniride.soap.dao.RegistreXmlDao;
import tn.fss.uniride.soap.exception.EtudiantInconnuException;
import tn.fss.uniride.soap.exception.FaultInfo;
import tn.fss.uniride.soap.exception.VerificationEchoueeException;
import tn.fss.uniride.soap.model.Etablissement;
import tn.fss.uniride.soap.model.EtudiantUniversite;

import java.util.List;

/** Couche métier du registre : règles de vérification d'un étudiant. */
public class RegistreMetier {

    private final RegistreXmlDao dao;

    public RegistreMetier(RegistreXmlDao dao) {
        this.dao = dao;
    }

    public EtudiantUniversite verifierEtudiant(String numInscription, String email)
            throws EtudiantInconnuException, VerificationEchoueeException {

        if (numInscription == null || numInscription.isBlank() || email == null || email.isBlank()) {
            throw echec("CHAMPS_OBLIGATOIRES", "Le numéro d'inscription et l'email sont obligatoires.");
        }
        numInscription = numInscription.trim();
        email = email.trim().toLowerCase();

        if (!numInscription.matches("[0-9]{8}")) {
            throw echec("FORMAT_INVALIDE", "Le numéro d'inscription doit contenir exactement 8 chiffres.");
        }

        EtudiantUniversite etudiant = dao.trouverParNumInscription(numInscription);
        if (etudiant == null) {
            throw new EtudiantInconnuException(
                    "Aucun étudiant avec le numéro " + numInscription + " dans le registre de l'université.");
        }
        if (!etudiant.getEmail().equalsIgnoreCase(email)) {
            throw echec("EMAIL_DIFFERENT",
                    "L'email ne correspond pas à l'email universitaire de cet étudiant.");
        }
        if (!"INSCRIT".equals(etudiant.getStatut())) {
            throw echec("STATUT_" + etudiant.getStatut(),
                    "Étudiant non autorisé : statut " + etudiant.getStatut()
                            + ". Seuls les étudiants actuellement inscrits peuvent utiliser UniRide.");
        }
        return etudiant;
    }

    public List<Etablissement> listerEtablissements() {
        return dao.listerEtablissements();
    }

    private static VerificationEchoueeException echec(String code, String message) {
        return new VerificationEchoueeException(message, new FaultInfo(code, message));
    }
}
