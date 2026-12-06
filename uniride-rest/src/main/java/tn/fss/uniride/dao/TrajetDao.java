package tn.fss.uniride.dao;

import tn.fss.uniride.model.Trajet;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Accès JDBC à la table trajet (avec jointure sur le conducteur). */
public class TrajetDao {

    private static final String SELECT =
            "SELECT t.*, CONCAT(e.prenom, ' ', e.nom) AS conducteur_nom, e.genre AS conducteur_genre, "
            + "e.voiture AS conducteur_voiture, e.etablissement_code AS conducteur_etab, "
            + "(SELECT COUNT(*) FROM demande d WHERE d.trajet_id = t.id AND d.statut = 'EN_ATTENTE') AS en_attente "
            + "FROM trajet t JOIN etudiant e ON e.id = t.conducteur_id ";

    /**
     * Recherche des trajets ACTIFS à venir, avec des filtres facultatifs.
     * La requête est construite dynamiquement mais toujours avec des paramètres "?" (pas d'injection SQL).
     */
    public List<Trajet> rechercher(Connection c, String depart, String destination, String date,
                                   Double prixMax, boolean entreEtudiantesSeulement) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT)
                .append("WHERE t.statut = 'ACTIF' AND t.places_disponibles > 0 ")
                .append("AND TIMESTAMP(t.date_depart, t.heure_depart) >= NOW() ");
        List<Object> params = new ArrayList<>();
        if (depart != null) {
            sql.append("AND t.ville_depart = ? ");
            params.add(depart);
        }
        if (destination != null) {
            sql.append("AND t.destination = ? ");
            params.add(destination);
        }
        if (date != null) {
            sql.append("AND t.date_depart = ? ");
            params.add(Date.valueOf(date));
        }
        if (prixMax != null) {
            sql.append("AND (t.prix IS NULL OR t.prix <= ?) ");
            params.add(prixMax);
        }
        if (entreEtudiantesSeulement) {
            sql.append("AND t.entre_etudiantes = TRUE ");
        }
        sql.append("ORDER BY t.date_depart, t.heure_depart");

        try (PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            return lister(ps);
        }
    }

    public List<Trajet> parConducteur(Connection c, int conducteurId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT
                + "WHERE t.conducteur_id = ? ORDER BY t.statut = 'ACTIF' DESC, t.date_depart DESC, t.heure_depart DESC")) {
            ps.setInt(1, conducteurId);
            return lister(ps);
        }
    }

    public Trajet trouverParId(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT + "WHERE t.id = ?")) {
            ps.setInt(1, id);
            List<Trajet> l = lister(ps);
            return l.isEmpty() ? null : l.get(0);
        }
    }

    /**
     * Verrouille la ligne du trajet jusqu'à la fin de la transaction (SELECT ... FOR UPDATE).
     * Deux conducteurs/passagers simultanés ne peuvent donc pas "voler" la même place.
     * @return le nombre de places disponibles, ou -1 si le trajet n'existe pas
     */
    public int verrouillerPlaces(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT places_disponibles FROM trajet WHERE id = ? FOR UPDATE")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    public int inserer(Connection c, Trajet t) throws SQLException {
        String sql = "INSERT INTO trajet (conducteur_id, ville_depart, destination, point_rdv, date_depart, heure_depart, "
                + "places_total, places_disponibles, prix, prix_conseille, distance_km, description, entre_etudiantes) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, t.getConducteurId());
            remplir(ps, 2, t);
            ps.setInt(8, t.getPlacesTotal());     // au départ : toutes les places sont disponibles
            ps.setObject(9, t.getPrix());
            ps.setObject(10, t.getPrixConseille());
            ps.setObject(11, t.getDistanceKm());
            ps.setString(12, t.getDescription());
            ps.setBoolean(13, t.isEntreEtudiantes());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public void mettreAJour(Connection c, Trajet t) throws SQLException {
        String sql = "UPDATE trajet SET ville_depart = ?, destination = ?, point_rdv = ?, date_depart = ?, heure_depart = ?, "
                + "places_total = ?, places_disponibles = ?, prix = ?, prix_conseille = ?, distance_km = ?, "
                + "description = ?, entre_etudiantes = ? WHERE id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            remplir(ps, 1, t);
            ps.setInt(7, t.getPlacesDisponibles());
            ps.setObject(8, t.getPrix());
            ps.setObject(9, t.getPrixConseille());
            ps.setObject(10, t.getDistanceKm());
            ps.setString(11, t.getDescription());
            ps.setBoolean(12, t.isEntreEtudiantes());
            ps.setInt(13, t.getId());
            ps.executeUpdate();
        }
    }

    /** Ajoute (delta > 0) ou retire (delta < 0) des places disponibles. */
    public void modifierPlaces(Connection c, int id, int delta) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE trajet SET places_disponibles = places_disponibles + ? WHERE id = ?")) {
            ps.setInt(1, delta);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void changerStatut(Connection c, int id, String statut) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE trajet SET statut = ? WHERE id = ?")) {
            ps.setString(1, statut);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void supprimer(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM trajet WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Les trajets ACTIFS dont la date est passée deviennent TERMINE. */
    public void terminerTrajetsPasses(Connection c) throws SQLException {
        try (Statement st = c.createStatement()) {
            st.executeUpdate("UPDATE trajet SET statut = 'TERMINE' "
                    + "WHERE statut = 'ACTIF' AND TIMESTAMP(date_depart, heure_depart) < NOW() - INTERVAL 3 HOUR");
        }
    }

    // ------------------------------------------------------------------ outils

    private void remplir(PreparedStatement ps, int debut, Trajet t) throws SQLException {
        ps.setString(debut, t.getVilleDepart());
        ps.setString(debut + 1, t.getDestination());
        ps.setString(debut + 2, t.getPointRdv());
        ps.setDate(debut + 3, Date.valueOf(t.getDateDepart()));
        ps.setTime(debut + 4, Time.valueOf(t.getHeureDepart() + ":00"));
        ps.setInt(debut + 5, t.getPlacesTotal());
    }

    private List<Trajet> lister(PreparedStatement ps) throws SQLException {
        List<Trajet> liste = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(mapper(rs));
            }
        }
        return liste;
    }

    private Trajet mapper(ResultSet rs) throws SQLException {
        Trajet t = new Trajet();
        t.setId(rs.getInt("id"));
        t.setConducteurId(rs.getInt("conducteur_id"));
        t.setConducteurNom(rs.getString("conducteur_nom"));
        t.setConducteurGenre(rs.getString("conducteur_genre"));
        t.setConducteurVoiture(rs.getString("conducteur_voiture"));
        t.setConducteurEtablissement(rs.getString("conducteur_etab"));
        t.setVilleDepart(rs.getString("ville_depart"));
        t.setDestination(rs.getString("destination"));
        t.setPointRdv(rs.getString("point_rdv"));
        t.setDateDepart(DaoUtil.date(rs, "date_depart"));
        t.setHeureDepart(DaoUtil.heure(rs, "heure_depart"));
        t.setPlacesTotal(rs.getInt("places_total"));
        t.setPlacesDisponibles(rs.getInt("places_disponibles"));
        t.setPrix(DaoUtil.decimal(rs, "prix"));
        t.setPrixConseille(DaoUtil.decimal(rs, "prix_conseille"));
        t.setDistanceKm(DaoUtil.entier(rs, "distance_km"));
        t.setDescription(rs.getString("description"));
        t.setEntreEtudiantes(rs.getBoolean("entre_etudiantes"));
        t.setStatut(rs.getString("statut"));
        t.setDateCreation(DaoUtil.dateTime(rs, "date_creation"));
        t.setDemandesEnAttente(rs.getInt("en_attente"));
        return t;
    }
}
