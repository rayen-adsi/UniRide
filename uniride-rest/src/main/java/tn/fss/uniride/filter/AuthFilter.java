package tn.fss.uniride.filter;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.ext.Provider;
import tn.fss.uniride.metier.AuthMetier;
import tn.fss.uniride.model.Erreur;

import java.security.Principal;

/**
 * Filtre exécuté AVANT chaque méthode annotée @Secured.
 * Il lit l'en-tête "Authorization: Bearer <jeton>", retrouve l'étudiant en base
 * et le place dans le SecurityContext. Sinon : réponse 401.
 */
@Secured
@Provider
@Priority(Priorities.AUTHENTICATION)
public class AuthFilter implements ContainerRequestFilter {

    private final AuthMetier authMetier = new AuthMetier();

    @Override
    public void filter(ContainerRequestContext requete) {
        String entete = requete.getHeaderString(HttpHeaders.AUTHORIZATION);
        if (entete == null || !entete.startsWith("Bearer ")) {
            refuser(requete, "Connexion requise : en-tête Authorization manquant.");
            return;
        }
        String token = entete.substring("Bearer ".length()).trim();
        Integer etudiantId;
        try {
            etudiantId = authMetier.etudiantDuJeton(token);
        } catch (Exception e) {
            requete.abortWith(Response.status(500)
                    .entity(new Erreur(500, "Base de données indisponible.")).type(MediaType.APPLICATION_JSON).build());
            return;
        }
        if (etudiantId == null) {
            refuser(requete, "Session expirée ou invalide : reconnecte-toi.");
            return;
        }

        final SecurityContext original = requete.getSecurityContext();
        final String id = String.valueOf(etudiantId);
        requete.setProperty("token", token);
        requete.setSecurityContext(new SecurityContext() {
            @Override public Principal getUserPrincipal() { return () -> id; }
            @Override public boolean isUserInRole(String role) { return false; }
            @Override public boolean isSecure() { return original.isSecure(); }
            @Override public String getAuthenticationScheme() { return "Bearer"; }
        });
    }

    private void refuser(ContainerRequestContext requete, String message) {
        requete.abortWith(Response.status(Response.Status.UNAUTHORIZED)
                .entity(new Erreur(401, message)).type(MediaType.APPLICATION_JSON).build());
    }
}
