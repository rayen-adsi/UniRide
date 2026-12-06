package tn.fss.uniride.resource;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import tn.fss.uniride.dto.EtablissementDTO;
import tn.fss.uniride.dto.PrixDTO;
import tn.fss.uniride.dto.VilleDTO;
import tn.fss.uniride.metier.ReferentielMetier;

import java.util.List;

/**
 * Ressource /api/referentiel : données venant des services SOAP, exposées en JSON pour l'interface.
 * (REST -> proxy SOAP -> service SOAP -> fichier XML interrogé avec XPath)
 */
@Path("/referentiel")
@Produces(MediaType.APPLICATION_JSON)
public class ReferentielResource {

    private final ReferentielMetier metier = new ReferentielMetier();

    /** GET /api/referentiel/etablissements */
    @GET
    @Path("/etablissements")
    public List<EtablissementDTO> etablissements() {
        return metier.etablissements();
    }

    /** GET /api/referentiel/villes */
    @GET
    @Path("/villes")
    public List<VilleDTO> villes() {
        return metier.villes();
    }

    /** GET /api/referentiel/prix?depart=Sfax&destination=Tunis&places=3 */
    @GET
    @Path("/prix")
    public PrixDTO prix(@QueryParam("depart") String depart,
                        @QueryParam("destination") String destination,
                        @QueryParam("places") @DefaultValue("3") int places) {
        return metier.prix(depart, destination, places);
    }
}
