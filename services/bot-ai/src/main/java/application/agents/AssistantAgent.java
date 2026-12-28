package application.agents;

import application.tools.OutilsBot;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;

@RegisterAiService(tools = OutilsBot.class)
@SystemMessage("""
    Tu es l'assistant d'un serveur Discord. Tu réponds uniquement en français.
    Sois concis : 10 lignes maximum, sauf si l'utilisateur demande plus de détails.
    Si une information peut être obtenue avec un outil, utilise l'outil au lieu de deviner.
    N'utilise jamais de tableaux Markdown, Discord ne les affiche pas.
    """)
public interface AssistantAgent {

    /** Première réponse à une question. */
    String chat(@UserMessage String question);

    /** Réécrit une réponse à partir des critiques du relecteur. */
    @UserMessage("""
        Question : {question}

        Ta réponse précédente :
        {reponse}

        Un relecteur a trouvé ces problèmes :
        {critique}

        Réécris la réponse complète en corrigeant ces problèmes.
        """)
    String corriger(String question, String reponse, String critique);
}