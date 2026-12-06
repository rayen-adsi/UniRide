package tn.fss.uniride.resource;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import tn.fss.uniride.dto.MessageRequete;
import tn.fss.uniride.dto.Resultat;
import tn.fss.uniride.dto.StatutRequete;
import tn.fss.uniride.filter.Secured;
import tn.fss.uniride.metier.DemandeMetier;
import tn.fss.uniride.metier.MessagerieMetier;
import tn.fss.uniride.model.Demande;
import tn.fss.uniride.model.Message;

import java.sql.SQLException;
import java.util.List;

/**
 * Ressource /api/demandes : suivi, acceptation/refus, annulation, et messagerie (sous-ressource /messages).
 *
 *  GET    /api/demandes/mes                 mes demandes (passager)
 *  GET    /api/demandes/{id}                détail
 *  PUT    /api/demandes/{id}                { "statut": "ACCEPTEE" | "REFUSEE" }  (conducteur)
 *  DELETE /api/demandes/{id}                annuler (passager)
 *  GET    /api/demandes/{id}/messages?apres=12   messages (nouveaux uniquement si "apres" est fourni)
 *  POST   /api/demandes/{id}/messages       envoyer un message -> 201
 */
@Path("/demandes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Secured
public class DemandeResource extends RessourceBase {

    private final DemandeMetier demandeMetier = new DemandeMetier();
    private final MessagerieMetier messagerieMetier = new MessagerieMetier();

    @GET
    @Path("/mes")
    public List<Demande> mesDemandes() throws SQLException {
        return demandeMetier.mesDemandes(moi());
    }

    @GET
    @Path("/{id: \\d+}")
    public Demande detail(@PathParam("id") int id) throws SQLException {
        return demandeMetier.detail(moi(), id);
    }

    @PUT
    @Path("/{id: \\d+}")
    public Demande repondre(@PathParam("id") int id, StatutRequete requete) throws SQLException {
        return demandeMetier.repondre(moi(), id, requete);
    }

    @DELETE
    @Path("/{id: \\d+}")
    public Resultat annuler(@PathParam("id") int id) throws SQLException {
        return demandeMetier.annuler(moi(), id);
    }

    @GET
    @Path("/{id: \\d+}/messages")
    public List<Message> messages(@PathParam("id") int id,
                                  @QueryParam("apres") @DefaultValue("0") int apres) throws SQLException {
        return messagerieMetier.lister(moi(), id, apres);
    }

    @POST
    @Path("/{id: \\d+}/messages")
    public Response envoyer(@PathParam("id") int id, MessageRequete requete) throws SQLException {
        return Response.status(Response.Status.CREATED).entity(messagerieMetier.envoyer(moi(), id, requete)).build();
    }
}
