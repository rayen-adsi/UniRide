package tn.fss.uniride.resource;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.SecurityContext;

/** Classe mère des ressources : donne l'id de l'étudiant connecté (placé par AuthFilter). */
public abstract class RessourceBase {

    @Context
    protected SecurityContext securite;

    protected int moi() {
        return Integer.parseInt(securite.getUserPrincipal().getName());
    }
}
