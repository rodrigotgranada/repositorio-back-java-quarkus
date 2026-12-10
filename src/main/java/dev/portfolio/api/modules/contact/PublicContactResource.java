package dev.portfolio.api.modules.contact;

import dev.portfolio.api.modules.contact.dto.ContactSubmittedResponse;
import dev.portfolio.api.modules.contact.dto.SubmitContactRequest;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.jboss.resteasy.reactive.RestResponse;

/**
 * Endpoint publico de envio de mensagens de contato (executado em Virtual Thread).
 */
@Path("/public/contact")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Public Contact", description = "Formulario publico de contato com anti-spam e Resend")
public class PublicContactResource {

    @Inject
    ContactService contactService;

    @POST
    @PermitAll
    @RunOnVirtualThread
    @Operation(summary = "Registra mensagem de contato e dispara notificacao por e-mail")
    public RestResponse<ContactSubmittedResponse> submit(@Valid SubmitContactRequest request) {
        ContactSubmittedResponse response = contactService.submitContact(request);
        RestResponse.Status status = "FILTERED".equals(response.status())
                ? RestResponse.Status.ACCEPTED
                : RestResponse.Status.CREATED;
        return RestResponse.status(status, response);
    }
}
