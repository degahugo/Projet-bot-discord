package org.acme.translation.api.resource;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.acme.translation.api.dto.TranslationRequest;
import org.acme.translation.api.dto.TranslationResponse;
import org.acme.translation.application.TranslationService;
import org.eclipse.microprofile.openapi.annotations.Operation;


@Path("/api/v1/translations")
public class TranslationResource {
    @Inject TranslationService service;

    @POST
    @Operation(operationId ="translate")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public TranslationResponse translate(TranslationRequest request) {
        return new TranslationResponse(service.translate(request.targetLanguage(),request.items()));
    }
}