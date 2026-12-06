package tn.fss.uniride.resource;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.GenericEntity;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import tn.fss.uniride.dto.DemandeRequete;
import tn.fss.uniride.dto.Resultat;
import tn.fss.uniride.filter.Secured;
import tn.fss.uniride.metier.DemandeMetier;
import tn.fss.uniride.metier.TrajetMetier;
import tn.fss.uniride.model.Demande;
import tn.fss.uniride.model.Trajet;

import java.net.URI;
import java.sql.SQLException;
import java.util.List;

/**
 * Ressource /api/trajets : CRUD complet des annonces + sous-ressource /demandes.
 *
 *  GET    /api/trajets                 recherche (JSON ou XML selon l'en-tête Accept)
 *  GET    /api/trajets/mes             mes trajets (conducteur)
 *  GET    /api/trajets/{id}            détail
 *  POST   /api/trajets                 publier         -> 201 + Location
 *  PUT    /api/trajets/{id}            modifier        -> 200
 *  DELETE /api/trajets/{id}            supprimer / annuler
 *  GET    /api/trajets/{id}/demandes   demandes reçues (conducteur)
 *  POST   /api/trajets/{id}/demandes   demander une place (passager) -> 201
 */
@Path("/trajets")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TrajetResource extends RessourceBase {

    private final TrajetMetier trajetMetier = new TrajetMetier();
    private final DemandeMetier demandeMetier = new DemandeMetier();

    @Context
    private UriInfo uriInfo;

    @GET
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public Response rechercher(@QueryParam("depart") String depart,
                               @QueryParam("destination") String destination,
                               @QueryParam("date") String date,
                               @QueryParam("prixMax") Double prixMax,
                               @QueryParam("entreEtudiantes") @DefaultValue("false") boolean entreEtudiantes)
            throws SQLException {
        List<Trajet> trajets = trajetMetier.rechercher(depart, destination, date, prixMax, entreEtudiantes);
        // GenericEntity conserve le type List<Trajet> : nécessaire pour la conversion en XML (JAXB)
        return Response.ok(new GenericEntity<List<Trajet>>(trajets) { }).build();
    }

    @GET
    @Path("/mes")
    @Secured
    public List<Trajet> mesTrajets() throws SQLException {
        return trajetMetier.mesTrajets(moi());
    }

    @GET
    @Path("/{id: \\d+}")
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public Trajet detail(@PathParam("id") int id) throws SQLException {
        return trajetMetier.detail(id);
    }

    @POST
    @Secured
    public Response publier(Trajet trajet) throws SQLException {
        Trajet cree = trajetMetier.creer(moi(), trajet);
        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(cree.getId())).build();
        return Response.created(location).entity(cree).build();
    }

    @PUT
    @Path("/{id: \\d+}")
    @Secured
    public Trajet modifier(@PathParam("id") int id, Trajet trajet) throws SQLException {
        return trajetMetier.modifier(moi(), id, trajet);
    }

    @DELETE
    @Path("/{id: \\d+}")
    @Secured
    public Resultat supprimer(@PathParam("id") int id) throws SQLException {
        return trajetMetier.supprimer(moi(), id);
    }

    @GET
    @Path("/{id: \\d+}/demandes")
    @Secured
    public List<Demande> demandesRecues(@PathParam("id") int id) throws SQLException {
        return demandeMetier.demandesDuTrajet(moi(), id);
    }

    @POST
    @Path("/{id: \\d+}/demandes")
    @Secured
    public Response demander(@PathParam("id") int id, DemandeRequete requete) throws SQLException {
        Demande d = demandeMetier.creer(moi(), id, requete);
        URI location = uriInfo.getBaseUriBuilder().path("demandes").path(String.valueOf(d.getId())).build();
        return Response.created(location).entity(d).build();
    }
}
