package tn.fss.uniride.metier;

import tn.fss.uniride.dao.DemandeDao;
import tn.fss.uniride.dao.EtudiantDao;
import tn.fss.uniride.dao.NotificationDao;
import tn.fss.uniride.dao.TrajetDao;
import tn.fss.uniride.dto.ProfilRequete;
import tn.fss.uniride.exception.MetierException;
import tn.fss.uniride.model.Demande;
import tn.fss.uniride.model.Etudiant;
import tn.fss.uniride.model.EtudiantStats;
import tn.fss.uniride.model.Trajet;
import tn.fss.uniride.util.Transaction;
import tn.fss.uniride.util.Verif;

import java.sql.SQLException;

/** Profil étudiant : lecture, modification, suppression du compte, statistiques. */
public class EtudiantMetier {

    private final EtudiantDao etudiantDao = new EtudiantDao();
    private final TrajetDao trajetDao = new TrajetDao();
    private final DemandeDao demandeDao = new DemandeDao();
    private final NotificationDao notificationDao = new NotificationDao();

    public Etudiant moi(int id) throws SQLException {
        Etudiant e = Transaction.lecture(c -> etudiantDao.trouverParId(c, id));
        if (e == null) {
            throw MetierException.notFound("Étudiant introuvable.");
        }
        return e;
    }

    /** Profil vu par un autre étudiant : on masque les données personnelles. */
    public Etudiant profilPublic(int id) throws SQLException {
        Etudiant e = moi(id);
        e.setEmail(null);
        e.setTelephone(null);
        e.setNumInscription(null);
        return e;
    }

    public EtudiantStats statistiques(int id) throws SQLException {
        return Transaction.lecture(c -> etudiantDao.statistiques(c, id));
    }

    public Etudiant modifierProfil(int id, ProfilRequete r) throws SQLException {
        if (r == null) {
            throw MetierException.badRequest("Corps de la requête manquant.");
        }
        Etudiant e = moi(id);
        String voiture = Verif.optionnel(r.getVoiture(), 80, "voiture");
        if (r.isEstConducteur() && voiture == null) {
            throw MetierException.badRequest("Indique ta voiture pour activer le mode conducteur.");
        }
        e.setTelephone(AuthMetier.validerTelephone(r.getTelephone()));
        e.setEstConducteur(r.isEstConducteur());
        e.setVoiture(r.isEstConducteur() ? voiture : e.getVoiture());
        e.setBio(Verif.optionnel(r.getBio(), 255, "bio"));
        Transaction.executer(c -> {
            etudiantDao.mettreAJourProfil(c, e);
            return null;
        });
        return e;
    }

    /**
     * Suppression du compte. Avant le DELETE (qui supprime en cascade), on garde les données cohérentes :
     *  - les places réservées comme passager sont rendues aux conducteurs ;
     *  - les passagers de ses trajets actifs sont prévenus.
     */
    public void supprimerCompte(int id) throws SQLException {
        Etudiant e = moi(id);
        String nom = e.getPrenom() + " " + e.getNom();
        Transaction.executer(c -> {
            for (Demande d : demandeDao.parPassager(c, id)) {
                if (("ACCEPTEE".equals(d.getStatut()) || "EN_ATTENTE".equals(d.getStatut()))
                        && "ACTIF".equals(d.getTrajetStatut())) {
                    if ("ACCEPTEE".equals(d.getStatut())) {
                        trajetDao.verrouillerPlaces(c, d.getTrajetId());
                        trajetDao.modifierPlaces(c, d.getTrajetId(), d.getNbPlaces());
                    }
                    notificationDao.inserer(c, d.getConducteurId(), "DEMANDE_ANNULEE", "Demande annulée",
                            nom + " a quitté UniRide : sa demande pour " + d.getVilleDepart() + " → "
                                    + d.getDestination() + " est annulée.", d.getTrajetId());
                }
            }
            for (Trajet t : trajetDao.parConducteur(c, id)) {
                if ("ACTIF".equals(t.getStatut())) {
                    for (Demande d : demandeDao.actives(c, t.getId())) {
                        notificationDao.inserer(c, d.getPassagerId(), "TRAJET_ANNULE", "Trajet annulé",
                                "Le trajet " + t.getVilleDepart() + " → " + t.getDestination() + " du "
                                        + t.getDateDepart() + " est annulé (compte du conducteur supprimé).", null);
                    }
                }
            }
            etudiantDao.supprimer(c, id);
            return null;
        });
    }
}
