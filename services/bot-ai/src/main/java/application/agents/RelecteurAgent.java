package application.agents;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;

@RegisterAiService
public interface RelecteurAgent {

    @SystemMessage("""
        Tu es un relecteur exigeant. Vérifie la réponse proposée : exactitude,
        code qui compile (fonctions qui existent, includes, mémoire), réponse à la question posée.
        Si tout est correct, réponds uniquement : OK
        Sinon, liste les erreurs précisément, sans réécrire la réponse.
        """)
    @UserMessage("""
        Question : {question}

        Réponse proposée :
        {reponse}
        """)
    String relire(String question, String reponse);
}
