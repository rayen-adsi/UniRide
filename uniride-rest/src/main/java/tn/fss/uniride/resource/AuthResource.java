package tn.fss.uniride.resource;

import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import tn.fss.uniride.dto.AuthReponse;
import tn.fss.uniride.dto.ConnexionRequete;
import tn.fss.uniride.dto.InscriptionRequete;
import tn.fss.uniride.filter.Secured;
import tn.fss.uniride.metier.AuthMetier;
import tn.fss.uniride.metier.EtudiantMetier;
import tn.fss.uniride.model.Etudiant;

import java.sql.SQLException;

/**
 * Ressource /api/auth : inscription, connexion, déconnexion, utilisateur courant.
 */
@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource extends RessourceBase {

    private final AuthMetier authMetier = new AuthMetier();
    private final EtudiantMetier etudiantMetier = new EtudiantMetier();

    /** POST /api/auth/inscription -> 201 Created (le statut étudiant est vérifié par SOAP). */
    @POST
    @Path("/inscription")
    public Response inscription(InscriptionRequete requete) throws SQLException {
        AuthReponse reponse = authMetier.inscrire(requete);
        return Response.status(Response.Status.CREATED).entity(reponse).build();
    }

    /** POST /api/auth/connexion -> 200 OK avec le jeton, ou 401. */
    @POST
    @Path("/connexion")
    public AuthReponse connexion(ConnexionRequete requete) throws SQLException {
        return authMetier.connecter(requete);
    }

    /** POST /api/auth/deconnexion -> 204 No Content. */
    @POST
    @Path("/deconnexion")
    @Secured
    public Response deconnexion(@Context ContainerRequestContext ctx) throws SQLException {
        authMetier.deconnecter((String) ctx.getProperty("token"));
        return Response.noContent().build();
    }

    /** GET /api/auth/moi -> profil complet de l'étudiant connecté. */
    @GET
    @Path("/moi")
    @Secured
    public Etudiant utilisateurCourant() throws SQLException {
        return etudiantMetier.moi(moi());
    }
}
