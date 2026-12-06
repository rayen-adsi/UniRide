package tn.fss.uniride.util;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Exécute un travail JDBC dans une TRANSACTION :
 *  - tout réussit  -> commit (toutes les modifications sont enregistrées)
 *  - une erreur    -> rollback (aucune modification n'est enregistrée)
 * La connexion est toujours fermée à la fin (try-with-resources).
 *
 * Exemple : Transaction.executer(c -> { dao.a(c); dao.b(c); return null; });
 */
public final class Transaction {

    @FunctionalInterface
    public interface Travail<T> {
        T executer(Connection c) throws SQLException;
    }

    private Transaction() { }

    /** Pour les écritures (plusieurs requêtes qui doivent réussir ensemble). */
    public static <T> T executer(Travail<T> travail) throws SQLException {
        try (Connection c = ConnexionBD.ouvrir()) {
            c.setAutoCommit(false);
            try {
                T resultat = travail.executer(c);
                c.commit();
                return resultat;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Pour les simples lectures (pas besoin de transaction). */
    public static <T> T lecture(Travail<T> travail) throws SQLException {
        try (Connection c = ConnexionBD.ouvrir()) {
            return travail.executer(c);
        }
    }
}
