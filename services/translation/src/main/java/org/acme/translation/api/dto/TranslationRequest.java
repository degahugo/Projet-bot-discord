package org.acme.translation.api.dto;

import org.acme.translation.domain.models.TextItem;
import java.util.List;

public record TranslationRequest(String targetLanguage,List<TextItem> items) {

}