package org.acme.bot.command;

import discord4j.core.object.entity.Message;
import jakarta.enterprise.context.ApplicationScoped;
import org.acme.bot.application.AssistantDiscordService;
import org.jboss.logging.Logger;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/**
 *
 * Discord command "/ask <question>" : sends the question to the assistant agent of bot-ai.
 * <p>
 * Flow : Discord message -> AssistantDiscordService -> REST client (HTTP POST) -> bot-ai -> LLM (LM Studio),
 * then the answer is sent back in the same Discord channel.
 * </p>
 */
@ApplicationScoped
public class AssistantCommandHandler implements CommandHandler {

    public static final String COMMAND = "!ask";

    static final String USAGE_MESSAGE = "Utilisation : `!ask <ta question>`";
    static final String EMPTY_ANSWER_MESSAGE = "L'assistant n'a rien répondu.";
    static final String API_ERROR_MESSAGE = "Impossible de joindre l'assistant : bot-ai ne répond pas. Réessaie plus tard.";

    /**
     * A Discord message cannot exceed 20000 characters
     */
    static final int DISCORD_MAX_LENGTH = 20000;

    private static final Logger LOG = Logger.getLogger(AssistantCommandHandler.class);

    private final AssistantDiscordService assistantService;

    public AssistantCommandHandler(AssistantDiscordService assistantService) {
        this.assistantService = assistantService;
    }

    /**
     * Accepts "/ask" alone (to display the usage) and "/ask <question>".
     */
    @Override
    public boolean supports(String content) {
        if (content == null) {
            return false;
        }
        String lower = content.strip().toLowerCase();
        return lower.equals(COMMAND) || lower.startsWith(COMMAND + " ") || lower.startsWith(COMMAND + "\n");
    }

    /**
     *
     * Same pattern as RoleCommandHandler : the blocking HTTP call runs on boundedElastic,
     * and if bot-ai is down the bot answers an error message instead of crashing.
     *
     */
    @Override
    public Mono<Void> handle(Message message) {
        String question = extractQuestion(message.getContent());

        Mono<String> response = question.isEmpty()
                ? Mono.just(USAGE_MESSAGE)
                : Mono.fromCallable(() -> assistantService.ask(question))
                .subscribeOn(Schedulers.boundedElastic())
                .map(AssistantCommandHandler::formatAnswer)
                .onErrorResume(error -> {
                    LOG.warnf(error, "Appel à bot-ai impossible pour %s", COMMAND);
                    return Mono.just(API_ERROR_MESSAGE);
                });

        return response
                .flatMap(text -> message.getChannel()
                        .flatMap(channel -> channel.createMessage(text)))
                .then();
    }

    /**
     *
     * Pure function : "/ask  Bonjour " -> "Bonjour".
     *
     * @param content the full content of the Discord message
     * @return the question without the command (empty if there is none)
     */
    static String extractQuestion(String content) {
        if (content == null) {
            return "";
        }
        String stripped = content.strip();
        if (stripped.length() <= COMMAND.length()) {
            return "";
        }
        return stripped.substring(COMMAND.length()).strip();
    }

    /**
     *
     * Pure function : cuts the answer to the Discord limit.
     *
     * @param answer the answer of the assistant
     * @return the text to send on Discord
     */
    static String formatAnswer(String answer) {
        if (answer == null || answer.isBlank()) {
            return EMPTY_ANSWER_MESSAGE;
        }
        if (answer.length() > DISCORD_MAX_LENGTH) {
            return answer.substring(0, DISCORD_MAX_LENGTH - 1) + "…";
        }
        return answer;
    }
}