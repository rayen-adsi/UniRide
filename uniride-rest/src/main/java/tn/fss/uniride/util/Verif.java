package tn.fss.uniride.util;

import tn.fss.uniride.exception.MetierException;

/** Petites fonctions de validation des entrées (renvoient une erreur 400 claire). */
public final class Verif {

    private Verif() { }

    public static String requis(String valeur, String champ) {
        if (valeur == null || valeur.trim().isEmpty()) {
            throw MetierException.badRequest("Le champ « " + champ + " » est obligatoire.");
        }
        return valeur.trim();
    }

    public static String optionnel(String valeur, int max, String champ) {
        if (valeur == null || valeur.trim().isEmpty()) {
            return null;
        }
        if (valeur.trim().length() > max) {
            throw MetierException.badRequest("Le champ « " + champ + " » ne doit pas dépasser " + max + " caractères.");
        }
        return valeur.trim();
    }

    public static void longueur(String valeur, int min, int max, String champ) {
        if (valeur.length() < min || valeur.length() > max) {
            throw MetierException.badRequest("Le champ « " + champ + " » doit contenir entre "
                    + min + " et " + max + " caractères.");
        }
    }

    /** Statut lisible dans les messages : ANNULE -> "annulé", REFUSEE -> "refusée"... */
    public static String libelle(String statut) {
        return switch (statut) {
            case "ACTIF" -> "actif";
            case "ANNULE" -> "annulé";
            case "TERMINE" -> "terminé";
            case "EN_ATTENTE" -> "en attente";
            case "ACCEPTEE" -> "acceptée";
            case "REFUSEE" -> "refusée";
            case "ANNULEE" -> "annulée";
            default -> statut.toLowerCase();
        };
    }

    public static void entre(int valeur, int min, int max, String champ) {
        if (valeur < min || valeur > max) {
            throw MetierException.badRequest("Le champ « " + champ + " » doit être entre " + min + " et " + max + ".");
        }
    }
}
