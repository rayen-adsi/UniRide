package tn.fss.uniride.dao;

import tn.fss.uniride.model.Etudiant;
import tn.fss.uniride.model.EtudiantStats;

import java.sql.*;

/** Accès JDBC à la table etudiant. */
public class EtudiantDao {

    public int inserer(Connection c, Etudiant e, String motDePasseHache) throws SQLException {
        String sql = "INSERT INTO etudiant (num_inscription, nom, prenom, email, mot_de_passe, telephone, genre, niveau, "
                + "filiere, etablissement_code, etablissement_nom, est_conducteur, voiture) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, e.getNumInscription());
            ps.setString(2, e.getNom());
            ps.setString(3, e.getPrenom());
            ps.setString(4, e.getEmail());
            ps.setString(5, motDePasseHache);
            ps.setString(6, e.getTelephone());
            ps.setString(7, e.getGenre());
            ps.setString(8, e.getNiveau());
            ps.setString(9, e.getFiliere());
            ps.setString(10, e.getEtablissementCode());
            ps.setString(11, e.getEtablissementNom());
            ps.setBoolean(12, e.isEstConducteur());
            ps.setString(13, e.getVoiture());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public Etudiant trouverParId(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM etudiant WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapper(rs) : null;
            }
        }
    }

    public Etudiant trouverParEmail(Connection c, String email) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM etudiant WHERE email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapper(rs) : null;
            }
        }
    }

    /** Renvoie le mot de passe haché (ou null). Séparé du modèle pour ne jamais l'exposer en JSON. */
    public String motDePasseHache(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT mot_de_passe FROM etudiant WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    public boolean existe(Connection c, String numInscription, String email) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT COUNT(*) FROM etudiant WHERE num_inscription = ? OR email = ?")) {
            ps.setString(1, numInscription);
            ps.setString(2, email);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public void mettreAJourProfil(Connection c, Etudiant e) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE etudiant SET telephone = ?, est_conducteur = ?, voiture = ?, bio = ? WHERE id = ?")) {
            ps.setString(1, e.getTelephone());
            ps.setBoolean(2, e.isEstConducteur());
            ps.setString(3, e.getVoiture());
            ps.setString(4, e.getBio());
            ps.setInt(5, e.getId());
            ps.executeUpdate();
        }
    }

    /** DELETE : les trajets, demandes, messages et notifications partent en cascade (ON DELETE CASCADE). */
    public int supprimer(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM etudiant WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    public EtudiantStats statistiques(Connection c, int id) throws SQLException {
        String sql = "SELECT "
                + " (SELECT COUNT(*) FROM trajet WHERE conducteur_id = ?) AS publies,"
                + " (SELECT COUNT(*) FROM demande WHERE passager_id = ? AND statut = 'ACCEPTEE') AS passager,"
                + " (SELECT COALESCE(SUM(d.nb_places),0) FROM demande d JOIN trajet t ON t.id = d.trajet_id"
                + "    WHERE t.conducteur_id = ? AND d.statut = 'ACCEPTEE') AS transportes,"
                + " (SELECT COALESCE(SUM(t.distance_km * d.nb_places),0) FROM demande d JOIN trajet t ON t.id = d.trajet_id"
                + "    WHERE (t.conducteur_id = ? OR d.passager_id = ?) AND d.statut = 'ACCEPTEE') AS km,"
                + " (SELECT COUNT(*) FROM demande d JOIN trajet t ON t.id = d.trajet_id"
                + "    WHERE t.conducteur_id = ? AND d.statut = 'EN_ATTENTE') AS attente";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 1; i <= 6; i++) {
                ps.setInt(i, id);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                EtudiantStats s = new EtudiantStats();
                s.setTrajetsPublies(rs.getInt("publies"));
                s.setTrajetsPassager(rs.getInt("passager"));
                s.setPassagersTransportes(rs.getInt("transportes"));
                s.setKmPartages(rs.getInt("km"));
                s.setCo2EconomiseKg(Math.round(rs.getInt("km") * 0.12 * 10) / 10.0);   // 0,12 kg CO2 / km évité
                s.setDemandesEnAttente(rs.getInt("attente"));
                return s;
            }
        }
    }

    private Etudiant mapper(ResultSet rs) throws SQLException {
        Etudiant e = new Etudiant();
        e.setId(rs.getInt("id"));
        e.setNumInscription(rs.getString("num_inscription"));
        e.setNom(rs.getString("nom"));
        e.setPrenom(rs.getString("prenom"));
        e.setEmail(rs.getString("email"));
        e.setTelephone(rs.getString("telephone"));
        e.setGenre(rs.getString("genre"));
        e.setNiveau(rs.getString("niveau"));
        e.setFiliere(rs.getString("filiere"));
        e.setEtablissementCode(rs.getString("etablissement_code"));
        e.setEtablissementNom(rs.getString("etablissement_nom"));
        e.setEstConducteur(rs.getBoolean("est_conducteur"));
        e.setVoiture(rs.getString("voiture"));
        e.setBio(rs.getString("bio"));
        e.setDateInscription(DaoUtil.dateTime(rs, "date_inscription"));
        return e;
    }
}
