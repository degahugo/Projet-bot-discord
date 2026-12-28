package org.acme.bot.application;

import jakarta.enterprise.context.ApplicationScoped;
import org.acme.bot.ai.client.api.AssistantApi;
import org.eclipse.microprofile.rest.client.inject.RestClient;


@ApplicationScoped
public class AssistantDiscordService {

    private final AssistantApi client;

    public AssistantDiscordService(@RestClient AssistantApi client) {
        this.client = client;
    }

    public String ask(String question) {
        String answer = client.askAssistant(question);
        return answer == null ? "" : answer.strip();
    }
}