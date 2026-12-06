package tn.fss.uniride.metier;

import tn.fss.uniride.dao.DemandeDao;
import tn.fss.uniride.dao.EtudiantDao;
import tn.fss.uniride.dao.NotificationDao;
import tn.fss.uniride.dao.TrajetDao;
import tn.fss.uniride.dto.DemandeRequete;
import tn.fss.uniride.dto.Resultat;
import tn.fss.uniride.dto.StatutRequete;
import tn.fss.uniride.exception.MetierException;
import tn.fss.uniride.model.Conversation;
import tn.fss.uniride.model.Demande;
import tn.fss.uniride.model.Etudiant;
import tn.fss.uniride.model.Trajet;
import tn.fss.uniride.util.Transaction;
import tn.fss.uniride.util.Verif;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/** Règles métier des demandes de réservation (cœur de UniRide). */
public class DemandeMetier {

    private final DemandeDao demandeDao = new DemandeDao();
    private final TrajetDao trajetDao = new TrajetDao();
    private final EtudiantDao etudiantDao = new EtudiantDao();
    private final NotificationDao notificationDao = new NotificationDao();

    /** Un passager envoie une demande de réservation. */
    public Demande creer(int passagerId, int trajetId, DemandeRequete r) throws SQLException {
        int nb = (r == null || r.getNbPlaces() == 0) ? 1 : r.getNbPlaces();
        Verif.entre(nb, 1, 8, "nombre de places");
        String message = Verif.optionnel(r == null ? null : r.getMessage(), 300, "message");

        return Transaction.executer(c -> {
            Trajet t = trajetDao.trouverParId(c, trajetId);
            if (t == null) {
                throw MetierException.notFound("Trajet n°" + trajetId + " introuvable.");
            }
            if (t.getConducteurId() == passagerId) {
                throw MetierException.badRequest("Tu ne peux pas réserver ton propre trajet 😄");
            }
            if (!"ACTIF".equals(t.getStatut()) || estPasse(t)) {
                throw MetierException.conflict("Ce trajet n'est plus disponible.");
            }
            Etudiant passager = etudiantDao.trouverParId(c, passagerId);
            if (t.isEntreEtudiantes() && !"F".equals(passager.getGenre())) {
                throw MetierException.forbidden("Ce trajet est réservé aux étudiantes.");
            }
            int dispo = trajetDao.verrouillerPlaces(c, trajetId);
            if (nb > dispo) {
                throw MetierException.conflict(dispo == 0 ? "Ce trajet est complet."
                        : "Il ne reste que " + dispo + " place(s) dans ce trajet.");
            }

            int demandeId;
            Demande existante = demandeDao.trouverParTrajetEtPassager(c, trajetId, passagerId);
            if (existante != null) {
                switch (existante.getStatut()) {
                    case "EN_ATTENTE" -> throw MetierException.conflict("Tu as déjà une demande en attente pour ce trajet.");
                    case "ACCEPTEE" -> throw MetierException.conflict("Ta place est déjà réservée dans ce trajet.");
                    case "REFUSEE" -> throw MetierException.conflict("Le conducteur a déjà refusé ta demande pour ce trajet.");
                    default -> {                                   // ANNULEE : on peut redemander
                        demandeDao.reactiver(c, existante.getId(), nb, message);
                        demandeId = existante.getId();
                    }
                }
            } else {
                demandeId = demandeDao.inserer(c, trajetId, passagerId, nb, message);
            }

            notificationDao.inserer(c, t.getConducteurId(), "NOUVELLE_DEMANDE", "Nouvelle demande 🙋",
                    passager.getPrenom() + " " + passager.getNom() + " demande " + nb + " place(s) pour "
                            + t.getVilleDepart() + " → " + t.getDestination() + " (" + t.getDateDepart() + ").",
                    demandeId);
            return demandeDao.trouverParId(c, demandeId);
        });
    }

    /**
     * Le conducteur accepte ou refuse. L'acceptation est une TRANSACTION :
     * verrou sur le trajet -> vérification des places -> diminution des places -> statut -> notification.
     */
    public Demande repondre(int conducteurId, int demandeId, StatutRequete r) throws SQLException {
        String statut = r == null ? null : Verif.requis(r.getStatut(), "statut").toUpperCase();
        if (!"ACCEPTEE".equals(statut) && !"REFUSEE".equals(statut)) {
            throw MetierException.badRequest("Le statut doit être ACCEPTEE ou REFUSEE.");
        }
        return Transaction.executer(c -> {
            Demande d = demandeDao.trouverParId(c, demandeId);
            if (d == null) {
                throw MetierException.notFound("Demande n°" + demandeId + " introuvable.");
            }
            if (d.getConducteurId() != conducteurId) {
                throw MetierException.forbidden("Seul le conducteur de ce trajet peut répondre à cette demande.");
            }
            if (!"EN_ATTENTE".equals(d.getStatut())) {
                throw MetierException.conflict("Cette demande est déjà " + Verif.libelle(d.getStatut()) + ".");
            }
            if (!"ACTIF".equals(d.getTrajetStatut())) {
                throw MetierException.conflict("Ce trajet n'est plus actif.");
            }
            String trajet = d.getVilleDepart() + " → " + d.getDestination();

            if ("ACCEPTEE".equals(statut)) {
                int dispo = trajetDao.verrouillerPlaces(c, d.getTrajetId());
                if (d.getNbPlaces() > dispo) {
                    throw MetierException.conflict("Plus assez de places : il reste " + dispo + " place(s).");
                }
                trajetDao.modifierPlaces(c, d.getTrajetId(), -d.getNbPlaces());
                demandeDao.changerStatut(c, demandeId, "ACCEPTEE");
                notificationDao.inserer(c, d.getPassagerId(), "DEMANDE_ACCEPTEE", "Demande acceptée 🎉",
                        d.getConducteurNom() + " a accepté ta demande pour " + trajet
                                + ". La messagerie est ouverte !", demandeId);

                // Trajet complet : les autres demandes en attente sont refusées automatiquement
                if (dispo - d.getNbPlaces() == 0) {
                    for (Demande autre : demandeDao.parTrajet(c, d.getTrajetId())) {
                        if ("EN_ATTENTE".equals(autre.getStatut())) {
                            demandeDao.changerStatut(c, autre.getId(), "REFUSEE");
                            notificationDao.inserer(c, autre.getPassagerId(), "DEMANDE_REFUSEE", "Trajet complet",
                                    "Le trajet " + trajet + " est maintenant complet.", autre.getId());
                        }
                    }
                }
            } else {
                demandeDao.changerStatut(c, demandeId, "REFUSEE");
                notificationDao.inserer(c, d.getPassagerId(), "DEMANDE_REFUSEE", "Demande refusée",
                        d.getConducteurNom() + " n'a pas pu accepter ta demande pour " + trajet + ".", demandeId);
            }
            return demandeDao.trouverParId(c, demandeId);
        });
    }

    /** Le passager annule sa demande ; si elle était acceptée, les places sont rendues au trajet. */
    public Resultat annuler(int passagerId, int demandeId) throws SQLException {
        return Transaction.executer(c -> {
            Demande d = demandeDao.trouverParId(c, demandeId);
            if (d == null) {
                throw MetierException.notFound("Demande n°" + demandeId + " introuvable.");
            }
            if (d.getPassagerId() != passagerId) {
                throw MetierException.forbidden("Seul le passager peut annuler sa demande (le conducteur peut la refuser).");
            }
            if (!"EN_ATTENTE".equals(d.getStatut()) && !"ACCEPTEE".equals(d.getStatut())) {
                throw MetierException.conflict("Cette demande est déjà " + Verif.libelle(d.getStatut()) + ".");
            }
            boolean etaitAcceptee = "ACCEPTEE".equals(d.getStatut());
            if (etaitAcceptee && "ACTIF".equals(d.getTrajetStatut())) {
                trajetDao.verrouillerPlaces(c, d.getTrajetId());
                trajetDao.modifierPlaces(c, d.getTrajetId(), d.getNbPlaces());
            }
            demandeDao.changerStatut(c, demandeId, "ANNULEE");
            notificationDao.inserer(c, d.getConducteurId(), "DEMANDE_ANNULEE", "Réservation annulée",
                    d.getPassagerNom() + " a annulé sa demande pour " + d.getVilleDepart() + " → "
                            + d.getDestination() + (etaitAcceptee ? " : " + d.getNbPlaces() + " place(s) libérée(s)." : "."),
                    demandeId);
            return new Resultat("ANNULEE", etaitAcceptee
                    ? "Réservation annulée, la place a été rendue au conducteur." : "Demande annulée.");
        });
    }

    public Demande detail(int etudiantId, int demandeId) throws SQLException {
        Demande d = Transaction.lecture(c -> demandeDao.trouverParId(c, demandeId));
        if (d == null) {
            throw MetierException.notFound("Demande n°" + demandeId + " introuvable.");
        }
        if (d.getPassagerId() != etudiantId && d.getConducteurId() != etudiantId) {
            throw MetierException.forbidden("Tu ne participes pas à cette demande.");
        }
        return d;
    }

    public List<Demande> demandesDuTrajet(int conducteurId, int trajetId) throws SQLException {
        return Transaction.lecture(c -> {
            Trajet t = trajetDao.trouverParId(c, trajetId);
            if (t == null) {
                throw MetierException.notFound("Trajet n°" + trajetId + " introuvable.");
            }
            if (t.getConducteurId() != conducteurId) {
                throw MetierException.forbidden("Seul le conducteur peut voir les demandes de ce trajet.");
            }
            return demandeDao.parTrajet(c, trajetId);
        });
    }

    public List<Demande> mesDemandes(int passagerId) throws SQLException {
        return Transaction.executer(c -> {
            trajetDao.terminerTrajetsPasses(c);
            return demandeDao.parPassager(c, passagerId);
        });
    }

    public List<Conversation> conversations(int etudiantId) throws SQLException {
        return Transaction.lecture(c -> demandeDao.conversations(c, etudiantId));
    }

    private static boolean estPasse(Trajet t) {
        return LocalDateTime.of(LocalDate.parse(t.getDateDepart()), LocalTime.parse(t.getHeureDepart()))
                .isBefore(LocalDateTime.now());
    }
}
