package tn.fss.uniride.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

/** Jetons de session (un jeton = une connexion active). */
public class JetonDao {

    public String creer(Connection c, int etudiantId, int dureeJours) throws SQLException {
        String token = UUID.randomUUID().toString();
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO jeton (token, etudiant_id, date_expiration) VALUES (?, ?, NOW() + INTERVAL ? DAY)")) {
            ps.setString(1, token);
            ps.setInt(2, etudiantId);
            ps.setInt(3, dureeJours);
            ps.executeUpdate();
        }
        return token;
    }

    /** @return l'id de l'étudiant si le jeton existe et n'a pas expiré, sinon null */
    public Integer trouverEtudiantId(Connection c, String token) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT etudiant_id FROM jeton WHERE token = ? AND date_expiration > NOW()")) {
            ps.setString(1, token);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }

    public void supprimer(Connection c, String token) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM jeton WHERE token = ?")) {
            ps.setString(1, token);
            ps.executeUpdate();
        }
    }
}
