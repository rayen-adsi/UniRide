package tn.fss.uniride.dao;

import tn.fss.uniride.model.Conversation;
import tn.fss.uniride.model.Demande;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Accès JDBC à la table demande (avec jointures trajet, passager et conducteur). */
public class DemandeDao {

    private static final String SELECT =
            "SELECT d.*, t.ville_depart, t.destination, t.date_depart, t.heure_depart, t.point_rdv, t.prix, "
            + "t.conducteur_id, t.statut AS trajet_statut, "
            + "CONCAT(p.prenom, ' ', p.nom) AS passager_nom, p.genre AS passager_genre, "
            + "p.etablissement_code AS passager_etab, p.telephone AS passager_tel, "
            + "CONCAT(c.prenom, ' ', c.nom) AS conducteur_nom, c.voiture AS conducteur_voiture, c.telephone AS conducteur_tel "
            + "FROM demande d "
            + "JOIN trajet t ON t.id = d.trajet_id "
            + "JOIN etudiant p ON p.id = d.passager_id "
            + "JOIN etudiant c ON c.id = t.conducteur_id ";

    public int inserer(Connection c, int trajetId, int passagerId, int nbPlaces, String message) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO demande (trajet_id, passager_id, nb_places, message) VALUES (?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, trajetId);
            ps.setInt(2, passagerId);
            ps.setInt(3, nbPlaces);
            ps.setString(4, message);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Une demande ANNULEE peut être renvoyée : on réutilise la ligne (contrainte UNIQUE trajet/passager). */
    public void reactiver(Connection c, int id, int nbPlaces, String message) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE demande SET statut = 'EN_ATTENTE', nb_places = ?, "
                + "message = ?, date_demande = NOW(), date_reponse = NULL WHERE id = ?")) {
            ps.setInt(1, nbPlaces);
            ps.setString(2, message);
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    public Demande trouverParId(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT + "WHERE d.id = ?")) {
            ps.setInt(1, id);
            List<Demande> l = lister(ps);
            return l.isEmpty() ? null : l.get(0);
        }
    }

    public Demande trouverParTrajetEtPassager(Connection c, int trajetId, int passagerId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT + "WHERE d.trajet_id = ? AND d.passager_id = ?")) {
            ps.setInt(1, trajetId);
            ps.setInt(2, passagerId);
            List<Demande> l = lister(ps);
            return l.isEmpty() ? null : l.get(0);
        }
    }

    public List<Demande> parTrajet(Connection c, int trajetId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT
                + "WHERE d.trajet_id = ? ORDER BY FIELD(d.statut,'EN_ATTENTE','ACCEPTEE','REFUSEE','ANNULEE'), d.date_demande")) {
            ps.setInt(1, trajetId);
            return lister(ps);
        }
    }

    public List<Demande> parPassager(Connection c, int passagerId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT
                + "WHERE d.passager_id = ? ORDER BY t.date_depart DESC, d.date_demande DESC")) {
            ps.setInt(1, passagerId);
            return lister(ps);
        }
    }

    /** Demandes encore "vivantes" d'un trajet (utile pour l'annulation du trajet). */
    public List<Demande> actives(Connection c, int trajetId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT
                + "WHERE d.trajet_id = ? AND d.statut IN ('EN_ATTENTE','ACCEPTEE')")) {
            ps.setInt(1, trajetId);
            return lister(ps);
        }
    }

    public int compterParTrajet(Connection c, int trajetId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM demande WHERE trajet_id = ?")) {
            ps.setInt(1, trajetId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public int placesReservees(Connection c, int trajetId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT COALESCE(SUM(nb_places),0) FROM demande WHERE trajet_id = ? AND statut = 'ACCEPTEE'")) {
            ps.setInt(1, trajetId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public void changerStatut(Connection c, int id, String statut) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE demande SET statut = ?, date_reponse = NOW() WHERE id = ?")) {
            ps.setString(1, statut);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void annulerToutesPourTrajet(Connection c, int trajetId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE demande SET statut = 'ANNULEE', date_reponse = NOW() "
                + "WHERE trajet_id = ? AND statut IN ('EN_ATTENTE','ACCEPTEE')")) {
            ps.setInt(1, trajetId);
            ps.executeUpdate();
        }
    }

    /**
     * Conversations d'un étudiant = demandes acceptées (ou annulées après acceptation et ayant des messages)
     * où il est passager OU conducteur, avec le dernier message et le nombre de messages non lus.
     */
    public List<Conversation> conversations(Connection c, int etudiantId) throws SQLException {
        String sql = "SELECT d.id AS demande_id, d.statut, t.id AS trajet_id, t.ville_depart, t.destination, "
                + "t.date_depart, t.heure_depart, "
                + "CASE WHEN t.conducteur_id = ? THEN 'CONDUCTEUR' ELSE 'PASSAGER' END AS mon_role, "
                + "CASE WHEN t.conducteur_id = ? THEN p.id ELSE c.id END AS autre_id, "
                + "CASE WHEN t.conducteur_id = ? THEN CONCAT(p.prenom,' ',p.nom) ELSE CONCAT(c.prenom,' ',c.nom) END AS autre_nom, "
                + "(SELECT m.contenu FROM message m WHERE m.demande_id = d.id ORDER BY m.id DESC LIMIT 1) AS dernier, "
                + "(SELECT m.date_envoi FROM message m WHERE m.demande_id = d.id ORDER BY m.id DESC LIMIT 1) AS date_dernier, "
                + "(SELECT COUNT(*) FROM message m WHERE m.demande_id = d.id AND m.lu = FALSE AND m.expediteur_id <> ?) AS non_lus "
                + "FROM demande d JOIN trajet t ON t.id = d.trajet_id "
                + "JOIN etudiant p ON p.id = d.passager_id JOIN etudiant c ON c.id = t.conducteur_id "
                + "WHERE (d.passager_id = ? OR t.conducteur_id = ?) "
                + "AND (d.statut = 'ACCEPTEE' OR EXISTS (SELECT 1 FROM message m WHERE m.demande_id = d.id)) "
                + "ORDER BY COALESCE(date_dernier, d.date_reponse) DESC";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 1; i <= 6; i++) {
                ps.setInt(i, etudiantId);
            }
            List<Conversation> liste = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Conversation cv = new Conversation();
                    cv.setDemandeId(rs.getInt("demande_id"));
                    cv.setStatut(rs.getString("statut"));
                    cv.setTrajetId(rs.getInt("trajet_id"));
                    cv.setVilleDepart(rs.getString("ville_depart"));
                    cv.setDestination(rs.getString("destination"));
                    cv.setDateDepart(DaoUtil.date(rs, "date_depart"));
                    cv.setHeureDepart(DaoUtil.heure(rs, "heure_depart"));
                    cv.setMonRole(rs.getString("mon_role"));
                    cv.setAutreId(rs.getInt("autre_id"));
                    cv.setAutreNom(rs.getString("autre_nom"));
                    cv.setDernierMessage(rs.getString("dernier"));
                    cv.setDateDernierMessage(DaoUtil.dateTime(rs, "date_dernier"));
                    cv.setNonLus(rs.getInt("non_lus"));
                    liste.add(cv);
                }
            }
            return liste;
        }
    }

    // ------------------------------------------------------------------ outils

    private List<Demande> lister(PreparedStatement ps) throws SQLException {
        List<Demande> liste = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(mapper(rs));
            }
        }
        return liste;
    }

    private Demande mapper(ResultSet rs) throws SQLException {
        Demande d = new Demande();
        d.setId(rs.getInt("id"));
        d.setTrajetId(rs.getInt("trajet_id"));
        d.setPassagerId(rs.getInt("passager_id"));
        d.setPassagerNom(rs.getString("passager_nom"));
        d.setPassagerGenre(rs.getString("passager_genre"));
        d.setPassagerEtablissement(rs.getString("passager_etab"));
        d.setNbPlaces(rs.getInt("nb_places"));
        d.setMessage(rs.getString("message"));
        d.setStatut(rs.getString("statut"));
        d.setDateDemande(DaoUtil.dateTime(rs, "date_demande"));
        d.setDateReponse(DaoUtil.dateTime(rs, "date_reponse"));
        d.setVilleDepart(rs.getString("ville_depart"));
        d.setDestination(rs.getString("destination"));
        d.setDateDepart(DaoUtil.date(rs, "date_depart"));
        d.setHeureDepart(DaoUtil.heure(rs, "heure_depart"));
        d.setPointRdv(rs.getString("point_rdv"));
        d.setPrix(DaoUtil.decimal(rs, "prix"));
        d.setConducteurId(rs.getInt("conducteur_id"));
        d.setConducteurNom(rs.getString("conducteur_nom"));
        d.setConducteurVoiture(rs.getString("conducteur_voiture"));
        d.setTrajetStatut(rs.getString("trajet_statut"));
        // Les numéros de téléphone ne sont partagés qu'une fois la demande acceptée (vie privée)
        if ("ACCEPTEE".equals(d.getStatut())) {
            d.setPassagerTelephone(rs.getString("passager_tel"));
            d.setConducteurTelephone(rs.getString("conducteur_tel"));
        }
        return d;
    }
}
