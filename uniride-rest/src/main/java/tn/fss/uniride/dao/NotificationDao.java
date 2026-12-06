package tn.fss.uniride.dao;

import tn.fss.uniride.model.Notification;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Accès JDBC à la table notification. */
public class NotificationDao {

    public void inserer(Connection c, int destinataireId, String type, String titre, String contenu,
                        Integer referenceId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO notification "
                + "(destinataire_id, type, titre, contenu, reference_id) VALUES (?,?,?,?,?)")) {
            ps.setInt(1, destinataireId);
            ps.setString(2, type);
            ps.setString(3, titre);
            ps.setString(4, contenu.length() > 300 ? contenu.substring(0, 297) + "..." : contenu);
            ps.setObject(5, referenceId);
            ps.executeUpdate();
        }
    }

    public List<Notification> lister(Connection c, int destinataireId, boolean nonLuesSeulement) throws SQLException {
        String sql = "SELECT * FROM notification WHERE destinataire_id = ? "
                + (nonLuesSeulement ? "AND lue = FALSE " : "") + "ORDER BY id DESC LIMIT 100";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, destinataireId);
            List<Notification> liste = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Notification n = new Notification();
                    n.setId(rs.getInt("id"));
                    n.setType(rs.getString("type"));
                    n.setTitre(rs.getString("titre"));
                    n.setContenu(rs.getString("contenu"));
                    n.setReferenceId(DaoUtil.entier(rs, "reference_id"));
                    n.setLue(rs.getBoolean("lue"));
                    n.setDateCreation(DaoUtil.dateTime(rs, "date_creation"));
                    liste.add(n);
                }
            }
            return liste;
        }
    }

    public int compterNonLues(Connection c, int destinataireId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT COUNT(*) FROM notification WHERE destinataire_id = ? AND lue = FALSE")) {
            ps.setInt(1, destinataireId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** @return 1 si la notification appartient bien au destinataire et a été modifiée, 0 sinon */
    public int marquerLue(Connection c, int id, int destinataireId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE notification SET lue = TRUE WHERE id = ? AND destinataire_id = ?")) {
            ps.setInt(1, id);
            ps.setInt(2, destinataireId);
            return ps.executeUpdate();
        }
    }

    public int toutMarquerLu(Connection c, int destinataireId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE notification SET lue = TRUE WHERE destinataire_id = ? AND lue = FALSE")) {
            ps.setInt(1, destinataireId);
            return ps.executeUpdate();
        }
    }

    public int supprimer(Connection c, int id, int destinataireId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "DELETE FROM notification WHERE id = ? AND destinataire_id = ?")) {
            ps.setInt(1, id);
            ps.setInt(2, destinataireId);
            return ps.executeUpdate();
        }
    }

    /** Évite d'empiler 20 notifications "nouveau message" pour la même conversation. */
    public void supprimerMessagesNonLus(Connection c, int destinataireId, int demandeId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM notification WHERE destinataire_id = ? "
                + "AND type = 'NOUVEAU_MESSAGE' AND reference_id = ? AND lue = FALSE")) {
            ps.setInt(1, destinataireId);
            ps.setInt(2, demandeId);
            ps.executeUpdate();
        }
    }

    /** Quand on ouvre une conversation, ses notifications "nouveau message" deviennent lues. */
    public void marquerMessagesLus(Connection c, int destinataireId, int demandeId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE notification SET lue = TRUE WHERE destinataire_id = ? "
                + "AND type = 'NOUVEAU_MESSAGE' AND reference_id = ?")) {
            ps.setInt(1, destinataireId);
            ps.setInt(2, demandeId);
            ps.executeUpdate();
        }
    }
}
