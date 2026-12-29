package api.resource;

import application.agents.BoucleAgentique;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;


@Path("/api/v1/agents")
@Tag(name = "Assistant", description = "Agents IA du bot")
public class AgentResource {

    @Inject
    BoucleAgentique boucle;

    @POST
    @Path("/assistant")
    @Operation(operationId = "askAssistant")
    @Consumes(MediaType.TEXT_PLAIN)
    @Produces(MediaType.TEXT_PLAIN)
    public String assistant(String question) {
        return boucle.repondre(question);
    }
}