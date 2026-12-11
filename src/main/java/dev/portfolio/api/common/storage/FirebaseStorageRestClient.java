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
 * Cliente REST server-side para upload no bucket via Google Cloud Storage JSON API.
 */
@RegisterRestClient(configKey = "firebase-storage")
public interface FirebaseStorageRestClient {

    @POST
    @Path("/upload/storage/v1/b/{bucket}/o")
    @Consumes("multipart/related")
    @Produces(MediaType.APPLICATION_JSON)
    GcsUploadResponse uploadMultipart(
            @PathParam("bucket") String bucket,
            @QueryParam("uploadType") String uploadType,
            @HeaderParam("Authorization") String authorization,
            @HeaderParam("Content-Type") String multipartContentType,
            byte[] payload
    );

    record GcsUploadResponse(String name, String bucket) {
    }
}
