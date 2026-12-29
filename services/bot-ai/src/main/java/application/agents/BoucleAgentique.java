package application.agents;

import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class BoucleAgentique {

    private static final int MAX_TOURS = 2;   // chaque tour = 2 appels LLM, donc ~30 s de plus

    @Inject
    AssistantAgent assistant;
    @Inject
    RelecteurAgent relecteur;

    public String repondre(String question) {
        String reponse = assistant.chat(question);

        for (int tour = 1; tour <= MAX_TOURS; tour++) {
            String critique = relecteur.relire(question, reponse);
            Log.infof("Tour %d, critique : %s", tour, critique);

            if (critique.strip().startsWith("OK")) {
                break;                         // le relecteur est satisfait
            }
            reponse = assistant.corriger(question, reponse, critique);
        }
        return reponse;
    }
}
