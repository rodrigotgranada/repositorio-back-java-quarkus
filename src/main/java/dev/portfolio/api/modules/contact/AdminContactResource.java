package dev.portfolio.api.modules.contact;

import dev.portfolio.api.common.util.PageResponse;
import dev.portfolio.api.modules.contact.dto.ContactMessageResponse;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.jboss.resteasy.reactive.RestResponse;

import java.util.UUID;

/**
 * Endpoints administrativos para caixa de mensagens de contato.
 */
@Path("/admin/contacts")
@RolesAllowed("ADMIN")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Admin Contacts", description = "Caixa de entrada administrativa de mensagens")
@SecurityRequirement(name = "BearerAuth")
public class AdminContactResource {

    @Inject
    ContactService contactService;

    @GET
    @Operation(summary = "Lista mensagens de contato paginadas")
    public PageResponse<ContactMessageResponse> list(
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size
    ) {
        return contactService.listAdmin(page, size);
    }

    @PATCH
    @Path("/{id}/read")
    @Operation(summary = "Marca mensagem de contato como lida")
    public ContactMessageResponse markRead(@PathParam("id") UUID id) {
        return contactService.markAsRead(id);
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Exclui mensagem de contato")
    public RestResponse<Void> delete(@PathParam("id") UUID id) {
        contactService.delete(id);
        return RestResponse.noContent();
    }
}
