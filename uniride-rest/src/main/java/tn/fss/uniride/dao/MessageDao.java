package tn.fss.uniride.dao;

import tn.fss.uniride.model.Message;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Accès JDBC à la table message. */
public class MessageDao {

    public int inserer(Connection c, int demandeId, int expediteurId, String contenu) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO message (demande_id, expediteur_id, contenu) VALUES (?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, demandeId);
            ps.setInt(2, expediteurId);
            ps.setString(3, contenu);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /**
     * Messages d'une conversation. Le paramètre "apresId" permet l'actualisation périodique :
     * l'interface ne récupère que les NOUVEAUX messages (id > dernier id déjà affiché).
     */
    public List<Message> lister(Connection c, int demandeId, int apresId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT m.*, CONCAT(e.prenom,' ',e.nom) AS expediteur_nom FROM message m "
                + "JOIN etudiant e ON e.id = m.expediteur_id WHERE m.demande_id = ? AND m.id > ? ORDER BY m.id")) {
            ps.setInt(1, demandeId);
            ps.setInt(2, apresId);
            List<Message> liste = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Message m = new Message();
                    m.setId(rs.getInt("id"));
                    m.setDemandeId(rs.getInt("demande_id"));
                    m.setExpediteurId(rs.getInt("expediteur_id"));
                    m.setExpediteurNom(rs.getString("expediteur_nom"));
                    m.setContenu(rs.getString("contenu"));
                    m.setDateEnvoi(DaoUtil.dateTime(rs, "date_envoi"));
                    m.setLu(rs.getBoolean("lu"));
                    liste.add(m);
                }
            }
            return liste;
        }
    }

    /** Marque comme lus les messages reçus (envoyés par l'autre personne). */
    public void marquerLus(Connection c, int demandeId, int lecteurId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE message SET lu = TRUE WHERE demande_id = ? AND expediteur_id <> ? AND lu = FALSE")) {
            ps.setInt(1, demandeId);
            ps.setInt(2, lecteurId);
            ps.executeUpdate();
        }
    }

    public int compterNonLus(Connection c, int etudiantId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT COUNT(*) FROM message m JOIN demande d ON d.id = m.demande_id JOIN trajet t ON t.id = d.trajet_id "
                + "WHERE m.lu = FALSE AND m.expediteur_id <> ? AND (d.passager_id = ? OR t.conducteur_id = ?)")) {
            ps.setInt(1, etudiantId);
            ps.setInt(2, etudiantId);
            ps.setInt(3, etudiantId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
