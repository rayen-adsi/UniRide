package tn.fss.uniride.exception;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import tn.fss.uniride.model.Erreur;

import java.sql.SQLException;

/**
 * Filet de sécurité : toute autre erreur renvoie aussi du JSON lisible par l'interface
 * (404 route inconnue, 405 verbe non autorisé, 500 erreur serveur...).
 */
@Provider
public class ErreurGeneraleMapper implements ExceptionMapper<Throwable> {

    @Override
    public Response toResponse(Throwable e) {
        int status;
        String message;
        if (e instanceof JsonProcessingException) {
            status = 400;
            message = "JSON invalide : vérifie la syntaxe et le type des champs envoyés.";
        } else if (e instanceof WebApplicationException wae) {
            status = wae.getResponse().getStatus();
            message = switch (status) {
                case 400 -> "Requête invalide (vérifie le format JSON envoyé).";
                case 404 -> "Ressource introuvable.";
                case 405 -> "Méthode HTTP non autorisée sur cette ressource.";
                case 415 -> "Type de contenu non supporté : envoie du JSON (Content-Type: application/json).";
                case 406 -> "Format de réponse non disponible.";
                default -> e.getMessage();
            };
        } else if (e instanceof SQLException || e.getCause() instanceof SQLException) {
            status = 500;
            message = "Erreur de base de données. Vérifie que MySQL est démarré.";
            e.printStackTrace();
        } else {
            status = 500;
            message = "Erreur interne du serveur : " + e.getMessage();
            e.printStackTrace();
        }
        return Response.status(status).entity(new Erreur(status, message)).type(MediaType.APPLICATION_JSON).build();
    }
}
