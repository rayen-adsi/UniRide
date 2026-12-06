package tn.fss.uniride.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Fournit des connexions JDBC à MySQL.
 * Chaque appel ouvre une connexion ; on la ferme avec try-with-resources dans la couche métier.
 */
public final class ConnexionBD {

    static {
        try {
            Class.forName(Config.get("db.driver"));   // chargement explicite du pilote (utile sous Tomcat)
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Pilote JDBC introuvable : " + Config.get("db.driver"), e);
        }
    }

    private ConnexionBD() { }

    public static Connection ouvrir() throws SQLException {
        return DriverManager.getConnection(Config.get("db.url"), Config.get("db.user"), Config.get("db.password"));
    }
}
