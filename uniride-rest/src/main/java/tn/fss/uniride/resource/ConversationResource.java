package tn.fss.uniride.resource;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import tn.fss.uniride.filter.Secured;
import tn.fss.uniride.metier.DemandeMetier;
import tn.fss.uniride.model.Conversation;

import java.sql.SQLException;
import java.util.List;

/** GET /api/conversations : liste des conversations (anciennes et en cours) de l'étudiant connecté. */
@Path("/conversations")
@Produces(MediaType.APPLICATION_JSON)
@Secured
public class ConversationResource extends RessourceBase {

    private final DemandeMetier metier = new DemandeMetier();

    @GET
    public List<Conversation> lister() throws SQLException {
        return metier.conversations(moi());
    }
}
