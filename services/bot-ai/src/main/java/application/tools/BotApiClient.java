package application.tools;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "bot-api")
@Path("/api/v1/roles")
public interface BotApiClient {
    @GET
    String listerRoles();   // renvoie le JSON brut
}