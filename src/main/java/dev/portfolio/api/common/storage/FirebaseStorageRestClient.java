package dev.portfolio.api.common.storage;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

/**
 * Cliente REST para upload de arquivos binarios no Firebase Storage JSON API.
 */
@RegisterRestClient(configKey = "firebase-storage")
public interface FirebaseStorageRestClient {

    @POST
    @Path("/v0/b/{bucket}/o")
    @Consumes(MediaType.APPLICATION_OCTET_STREAM)
    @Produces(MediaType.APPLICATION_JSON)
    FirebaseUploadResponse uploadObject(
            @PathParam("bucket") String bucket,
            @QueryParam("uploadType") String uploadType,
            @QueryParam("name") String objectName,
            @HeaderParam("Authorization") String authorization,
            @HeaderParam("Content-Type") String fileContentType,
            byte[] payload
    );

    record FirebaseUploadResponse(String name, String bucket, String downloadTokens) {
    }
}
