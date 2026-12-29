package org.acme.translation.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.acme.translation.domain.models.TextItem;

import java.util.List;

@ApplicationScoped
public class TranslationService {

    @Inject
    TranslationAgent agent;

    @Inject
    LocalTranslationAgent localAgent;

    @Inject
    ObjectMapper mapper;

    public List<TextItem> translate(String targetLanguage, List<TextItem> items) {
        String json = toJson(items);
        try {
            return agent.translate(targetLanguage, json).items();
        } catch (RuntimeException e) {
            Log.warnf("Modèle de la fac indisponible (%s), passage au modèle local", e.getMessage());
            return localAgent.translate(targetLanguage, json).items();
        }
    }

    private String toJson(List<TextItem> items) {
        try {
            return mapper.writeValueAsString(items);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Textes impossibles à convertir en JSON", e);
        }
    }
}