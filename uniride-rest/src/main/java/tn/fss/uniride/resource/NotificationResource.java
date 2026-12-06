package tn.fss.uniride.resource;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import tn.fss.uniride.dto.Compteur;
import tn.fss.uniride.dto.Resultat;
import tn.fss.uniride.filter.Secured;
import tn.fss.uniride.metier.NotificationMetier;
import tn.fss.uniride.model.Notification;

import java.sql.SQLException;
import java.util.List;

/**
 * Ressource /api/notifications.
 *
 *  GET    /api/notifications?nonLues=true
 *  GET    /api/notifications/compteur      (appelé périodiquement par l'interface)
 *  PUT    /api/notifications/{id}          marquer comme lue -> 204
 *  PUT    /api/notifications/lues          tout marquer comme lu
 *  DELETE /api/notifications/{id}          -> 204
 */
@Path("/notifications")
@Produces(MediaType.APPLICATION_JSON)
@Secured
public class NotificationResource extends RessourceBase {

    private final NotificationMetier metier = new NotificationMetier();

    @GET
    public List<Notification> lister(@QueryParam("nonLues") @DefaultValue("false") boolean nonLues)
            throws SQLException {
        return metier.lister(moi(), nonLues);
    }

    @GET
    @Path("/compteur")
    public Compteur compteur() throws SQLException {
        return metier.compteur(moi());
    }

    @PUT
    @Path("/{id: \\d+}")
    public Response marquerLue(@PathParam("id") int id) throws SQLException {
        metier.marquerLue(moi(), id);
        return Response.noContent().build();
    }

    @PUT
    @Path("/lues")
    public Resultat toutMarquerLu() throws SQLException {
        int n = metier.toutMarquerLu(moi());
        return new Resultat("LUES", n + " notification(s) marquée(s) comme lue(s).");
    }

    @DELETE
    @Path("/{id: \\d+}")
    public Response supprimer(@PathParam("id") int id) throws SQLException {
        metier.supprimer(moi(), id);
        return Response.noContent().build();
    }
}
