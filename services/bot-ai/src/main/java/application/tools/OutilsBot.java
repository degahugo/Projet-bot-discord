package application.tools;

import dev.langchain4j.agent.tool.Tool;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Outils que le LLM peut appeler pendant qu'il construit sa réponse.
 */
@ApplicationScoped
public class OutilsBot {

    // Client REST vers bot-api (voir BotApiClient.java, dans le même dossier)
    @Inject
    @RestClient
    BotApiClient botApi;

    @Tool("Donne la date et l'heure actuelles à Paris. À utiliser dès que la question dépend du jour ou de l'heure.")
    public String dateHeureActuelle() {
        return ZonedDateTime.now(ZoneId.of("Europe/Paris")).toString();
    }

    @Tool("Liste les rôles Discord enregistrés dans la base du bot. À utiliser pour toute question sur les rôles du serveur.")
    public String listerRoles() {
        try {
            return botApi.listerRoles();
        } catch (Exception e) {
            io.quarkus.logging.Log.error("Appel à bot-api échoué", e);
            return "Erreur : bot-api est injoignable.";   // ne jamais laisser une exception remonter au LLM
        }
    }
}