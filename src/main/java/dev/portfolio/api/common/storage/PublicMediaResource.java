package dev.portfolio.api.common.storage;

import dev.portfolio.api.common.exception.NotFoundException;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.io.IOException;
import java.nio.file.Files;

/**
 * Servico publico de leitura para midias armazenadas no fallback local.
 */
@Path("/public/media")
@Tag(name = "Public Media", description = "Entrega de arquivos locais em desenvolvimento")
public class PublicMediaResource {

    @Inject
    StorageService storageService;

    @GET
    @Path("/{fileName}")
    @PermitAll
    @RunOnVirtualThread
    @Operation(summary = "Retorna arquivo de midia armazenado localmente")
    public Response download(
            @PathParam("fileName") String fileName,
            @QueryParam("download") @DefaultValue("false") boolean download
    ) {
        StorageService.LocalMediaFile mediaFile = storageService.loadLocal(fileName)
                .orElseThrow(() -> new NotFoundException("Media file not found."));

        try {
            byte[] bytes = Files.readAllBytes(mediaFile.path());
            String dispositionType = download ? "attachment" : "inline";
            String safeFileName = mediaFile.path().getFileName().toString().replace("\"", "");
            return Response.ok(bytes, mediaFile.contentType())
                    .header("Content-Disposition", dispositionType + "; filename=\"" + safeFileName + "\"")
                    .header("Cache-Control", "public, max-age=300")
                    .build();
        } catch (IOException ex) {
            throw new NotFoundException("Unable to read media file.");
        }
    }
}
