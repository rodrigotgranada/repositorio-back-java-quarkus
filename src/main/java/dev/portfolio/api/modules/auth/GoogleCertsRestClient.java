package dev.portfolio.api.modules.auth;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import java.util.Map;

/**
 * REST Client para baixar as chaves publicas X.509 oficiais do Firebase Auth.
 */
@RegisterRestClient(configKey = "google-securetoken")
public interface GoogleCertsRestClient {

    @GET
    @Path("/robot/v1/metadata/x509/securetoken@system.gserviceaccount.com")
    @Produces(MediaType.APPLICATION_JSON)
    Map<String, String> fetchPublicCertificates();
}
