package tn.fss.uniride.resource;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import tn.fss.uniride.dto.ProfilRequete;
import tn.fss.uniride.filter.Secured;
import tn.fss.uniride.metier.EtudiantMetier;
import tn.fss.uniride.model.Etudiant;
import tn.fss.uniride.model.EtudiantStats;

import java.sql.SQLException;

/** Ressource /api/etudiants : profil (Read, Update, Delete du CRUD étudiant). */
@Path("/etudiants")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Secured
public class EtudiantResource extends RessourceBase {

    private final EtudiantMetier metier = new EtudiantMetier();

    /** GET /api/etudiants/moi/stats */
    @GET
    @Path("/moi/stats")
    public EtudiantStats statistiques() throws SQLException {
        return metier.statistiques(moi());
    }

    /** PUT /api/etudiants/moi -> 200 avec le profil modifié */
    @PUT
    @Path("/moi")
    public Etudiant modifier(ProfilRequete requete) throws SQLException {
        return metier.modifierProfil(moi(), requete);
    }

    /** DELETE /api/etudiants/moi -> 204 */
    @DELETE
    @Path("/moi")
    public Response supprimer() throws SQLException {
        metier.supprimerCompte(moi());
        return Response.noContent().build();
    }

    /** GET /api/etudiants/{id} -> profil public (sans email ni téléphone) */
    @GET
    @Path("/{id: \\d+}")
    public Etudiant profilPublic(@PathParam("id") int id) throws SQLException {
        return metier.profilPublic(id);
    }
}
