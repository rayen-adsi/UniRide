package tn.fss.uniride.metier;

import tn.fss.uniride.dao.DemandeDao;
import tn.fss.uniride.dao.EtudiantDao;
import tn.fss.uniride.dao.NotificationDao;
import tn.fss.uniride.dao.TrajetDao;
import tn.fss.uniride.dto.Resultat;
import tn.fss.uniride.exception.MetierException;
import tn.fss.uniride.model.Demande;
import tn.fss.uniride.model.Etudiant;
import tn.fss.uniride.model.Trajet;
import tn.fss.uniride.service.soap.TarificationClient;
import tn.fss.uniride.soapclient.tarification.PrixConseille;
import tn.fss.uniride.util.Transaction;
import tn.fss.uniride.util.Verif;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Règles métier des trajets (annonces des conducteurs). */
public class TrajetMetier {

    private final TrajetDao trajetDao = new TrajetDao();
    private final DemandeDao demandeDao = new DemandeDao();
    private final EtudiantDao etudiantDao = new EtudiantDao();
    private final NotificationDao notificationDao = new NotificationDao();

    public List<Trajet> rechercher(String depart, String destination, String date,
                                   Double prixMax, boolean entreEtudiantes) throws SQLException {
        String d = vide(depart), a = vide(destination), j = vide(date);
        if (j != null) {
            try {
                LocalDate.parse(j);
            } catch (DateTimeParseException e) {
                throw MetierException.badRequest("Date invalide : utilise le format AAAA-MM-JJ.");
            }
        }
        if (prixMax != null && prixMax < 0) {
            throw MetierException.badRequest("Le prix maximum doit être positif.");
        }
        return Transaction.lecture(c -> trajetDao.rechercher(c, d, a, j, prixMax, entreEtudiantes));
    }

    public Trajet detail(int id) throws SQLException {
        Trajet t = Transaction.lecture(c -> trajetDao.trouverParId(c, id));
        if (t == null) {
            throw MetierException.notFound("Trajet n°" + id + " introuvable.");
        }
        return t;
    }

    public List<Trajet> mesTrajets(int conducteurId) throws SQLException {
        return Transaction.executer(c -> {
            trajetDao.terminerTrajetsPasses(c);
            return trajetDao.parConducteur(c, conducteurId);
        });
    }

    public Trajet creer(int conducteurId, Trajet t) throws SQLException {
        Etudiant conducteur = Transaction.lecture(c -> etudiantDao.trouverParId(c, conducteurId));
        if (!conducteur.isEstConducteur()) {
            throw MetierException.forbidden("Active le mode conducteur dans ton profil pour publier un trajet.");
        }
        valider(t, conducteur);
        appliquerPrixConseille(t);
        t.setConducteurId(conducteurId);
        int id = Transaction.executer(c -> trajetDao.inserer(c, t));
        return detail(id);
    }

    public Trajet modifier(int conducteurId, int id, Trajet t) throws SQLException {
        Trajet ancien = verifierProprietaire(conducteurId, id);
        if (!"ACTIF".equals(ancien.getStatut())) {
            throw MetierException.conflict("Ce trajet est " + Verif.libelle(ancien.getStatut())
                    + " : il ne peut plus être modifié.");
        }
        Etudiant conducteur = Transaction.lecture(c -> etudiantDao.trouverParId(c, conducteurId));
        valider(t, conducteur);
        t.setId(id);

        return Transaction.executer(c -> {
            int reservees = demandeDao.placesReservees(c, id);
            if (t.getPlacesTotal() < reservees) {
                throw MetierException.conflict("Tu as déjà accepté " + reservees
                        + " place(s) : impossible de proposer moins de places.");
            }
            List<Demande> actives = demandeDao.actives(c, id);
            if (t.isEntreEtudiantes() && actives.stream().anyMatch(d -> !"F".equals(d.getPassagerGenre()))) {
                throw MetierException.conflict("Un passager a déjà fait une demande : impossible de passer le trajet "
                        + "en « entre étudiantes ».");
            }
            t.setPlacesDisponibles(t.getPlacesTotal() - reservees);
            appliquerPrixConseille(t);
            trajetDao.mettreAJour(c, t);
            for (Demande d : actives) {
                if ("ACCEPTEE".equals(d.getStatut())) {
                    notificationDao.inserer(c, d.getPassagerId(), "TRAJET_MODIFIE", "Trajet modifié ✏️",
                            ancien.getConducteurNom() + " a modifié le trajet " + t.getVilleDepart() + " → "
                                    + t.getDestination() + " : départ le " + t.getDateDepart() + " à "
                                    + t.getHeureDepart() + ".", id);
                }
            }
            return trajetDao.trouverParId(c, id);
        });
    }

    /**
     * DELETE d'un trajet :
     *  - aucune demande reçue  -> suppression définitive de la ligne ;
     *  - sinon                 -> le trajet passe en ANNULE (on garde l'historique), les demandes sont
     *                             annulées et les passagers notifiés.
     */
    public Resultat supprimer(int conducteurId, int id) throws SQLException {
        Trajet t = verifierProprietaire(conducteurId, id);
        return Transaction.executer(c -> {
            if (demandeDao.compterParTrajet(c, id) == 0) {
                trajetDao.supprimer(c, id);
                return new Resultat("SUPPRIME", "Trajet supprimé.");
            }
            if (!"ACTIF".equals(t.getStatut())) {
                throw MetierException.conflict("Ce trajet est déjà " + Verif.libelle(t.getStatut()) + ".");
            }
            List<Demande> actives = demandeDao.actives(c, id);
            demandeDao.annulerToutesPourTrajet(c, id);
            trajetDao.changerStatut(c, id, "ANNULE");
            for (Demande d : actives) {
                notificationDao.inserer(c, d.getPassagerId(), "TRAJET_ANNULE", "Trajet annulé 😕",
                        t.getConducteurNom() + " a annulé le trajet " + t.getVilleDepart() + " → "
                                + t.getDestination() + " du " + t.getDateDepart() + ".", id);
            }
            return new Resultat("ANNULE", "Trajet annulé : " + actives.size() + " passager(s) prévenu(s).");
        });
    }

    // ------------------------------------------------------------------ règles de validation

    private void valider(Trajet t, Etudiant conducteur) {
        if (t == null) {
            throw MetierException.badRequest("Corps de la requête manquant.");
        }
        t.setVilleDepart(Verif.requis(t.getVilleDepart(), "ville de départ"));
        t.setDestination(Verif.requis(t.getDestination(), "destination"));
        Verif.longueur(t.getVilleDepart(), 2, 50, "ville de départ");
        Verif.longueur(t.getDestination(), 2, 50, "destination");
        if (t.getVilleDepart().equalsIgnoreCase(t.getDestination())) {
            throw MetierException.badRequest("La ville de départ et la destination doivent être différentes.");
        }
        t.setPointRdv(Verif.optionnel(t.getPointRdv(), 120, "point de rendez-vous"));
        t.setDescription(Verif.optionnel(t.getDescription(), 500, "description"));

        LocalDate date;
        LocalTime heure;
        try {
            date = LocalDate.parse(Verif.requis(t.getDateDepart(), "date de départ"));
        } catch (DateTimeParseException e) {
            throw MetierException.badRequest("Date de départ invalide : format AAAA-MM-JJ attendu.");
        }
        try {
            heure = LocalTime.parse(Verif.requis(t.getHeureDepart(), "heure de départ"));
        } catch (DateTimeParseException e) {
            throw MetierException.badRequest("Heure de départ invalide : format HH:MM attendu.");
        }
        LocalDateTime depart = LocalDateTime.of(date, heure);
        if (depart.isBefore(LocalDateTime.now())) {
            throw MetierException.badRequest("La date et l'heure de départ sont déjà passées.");
        }
        if (date.isAfter(LocalDate.now().plusDays(90))) {
            throw MetierException.badRequest("On ne peut pas publier un trajet plus de 90 jours à l'avance.");
        }
        t.setDateDepart(date.toString());
        t.setHeureDepart(heure.toString().substring(0, 5));

        Verif.entre(t.getPlacesTotal(), 1, 8, "nombre de places");
        if (t.getPrix() != null && (t.getPrix() < 0 || t.getPrix() > 200)) {
            throw MetierException.badRequest("Le prix doit être entre 0 et 200 DT.");
        }
        if (t.isEntreEtudiantes() && !"F".equals(conducteur.getGenre())) {
            throw MetierException.forbidden("Seules les conductrices peuvent proposer un trajet « entre étudiantes ».");
        }
    }

    /** Appel du service SOAP Tarification ; si le service est arrêté, le trajet est publié sans prix conseillé. */
    private void appliquerPrixConseille(Trajet t) {
        PrixConseille p = TarificationClient.calculerPrixSansErreur(t.getVilleDepart(), t.getDestination(),
                t.getPlacesTotal());
        t.setPrixConseille(p == null ? null : p.getPrixParPlace());
        t.setDistanceKm(p == null ? null : p.getDistanceKm());
    }

    private Trajet verifierProprietaire(int conducteurId, int id) throws SQLException {
        Trajet t = detail(id);
        if (t.getConducteurId() != conducteurId) {
            throw MetierException.forbidden("Ce trajet appartient à un autre conducteur.");
        }
        return t;
    }

    private static String vide(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
