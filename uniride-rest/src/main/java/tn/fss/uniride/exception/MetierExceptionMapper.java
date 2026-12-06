package tn.fss.uniride.exception;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import tn.fss.uniride.model.Erreur;

/** Transforme une MetierException en réponse HTTP JSON : { "status": 409, "message": "..." } */
@Provider
public class MetierExceptionMapper implements ExceptionMapper<MetierException> {

    @Override
    public Response toResponse(MetierException e) {
        return Response.status(e.getStatus())
                .entity(new Erreur(e.getStatus(), e.getMessage()))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
