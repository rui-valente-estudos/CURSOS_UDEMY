package pt.ecommerce.ws.rest;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;

@ApplicationPath("/api")
public class JaxRsActivator extends Application {
    // O contentor JAX-RS (RESTEasy no WildFly 20) regista automaticamente
    // todos os recursos anotados com @Path dentro da aplicação.
}
