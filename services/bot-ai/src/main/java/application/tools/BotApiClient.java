package application.tools;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "bot-api")
@Path("/api/v1/roles")
public interface BotApiClient {
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    String listerRoles();   // renvoie le JSON brut
}