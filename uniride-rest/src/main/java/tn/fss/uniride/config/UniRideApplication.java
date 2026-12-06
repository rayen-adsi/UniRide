package tn.fss.uniride.config;

import jakarta.ws.rs.ApplicationPath;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;

/**
 * Point d'entrée JAX-RS : toutes les ressources REST sont sous /api
 * (ex. http://localhost:8080/uniride/api/trajets).
 * Jersey scanne le package tn.fss.uniride pour trouver les @Path et les @Provider.
 */
@ApplicationPath("/api")
public class UniRideApplication extends ResourceConfig {

    public UniRideApplication() {
        packages("tn.fss.uniride");
        register(JacksonFeature.class);     // JSON <-> objets Java
    }
}
