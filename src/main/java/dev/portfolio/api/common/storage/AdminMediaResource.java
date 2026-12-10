package dev.portfolio.api.common.storage;

import dev.portfolio.api.common.exception.BusinessRuleException;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

/**
 * Endpoint administrativo canonico de upload de midias ("file").
 */
@Path("/admin/media")
@RolesAllowed("ADMIN")
@Tag(name = "Admin Media", description = "Upload seguro de imagens e curriculo PDF")
@SecurityRequirement(name = "BearerAuth")
public class AdminMediaResource {

    @Inject
    UploadValidationService validationService;

    @Inject
    StorageService storageService;

    @POST
    @Path("/upload")
    @RunOnVirtualThread
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Realiza upload de imagem ou PDF usando o campo multipart 'file'")
    public StoredMedia upload(@RestForm("file") FileUpload file) {
        if (file == null || file.uploadedFile() == null) {
            throw new BusinessRuleException("Multipart field 'file' is required.");
        }

        MediaUploadCommand command = validationService.validateAndPrepare(
                file.uploadedFile(),
                file.fileName(),
                file.contentType(),
                file.size()
        );
        return storageService.store(command);
    }
}
