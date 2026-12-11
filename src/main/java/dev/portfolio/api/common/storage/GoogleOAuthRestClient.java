package dev.portfolio.api.common.storage;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

/**
 * Cliente REST para troca de JWT Service Account por OAuth2 Access Token no Google.
 */
@RegisterRestClient(configKey = "google-oauth2")
public interface GoogleOAuthRestClient {

    @POST
    @Path("/token")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.APPLICATION_JSON)
    OAuthTokenResponse exchangeJwt(
            @FormParam("grant_type") String grantType,
            @FormParam("assertion") String assertion
    );

    record OAuthTokenResponse(String access_token, long expires_in, String token_type) {
    }
}
