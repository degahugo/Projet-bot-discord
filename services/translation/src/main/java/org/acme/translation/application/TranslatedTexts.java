package org.acme.translation.application;

import org.acme.translation.domain.models.TextItem;
import java.util.List;

public record TranslatedTexts(List<TextItem> items){

}