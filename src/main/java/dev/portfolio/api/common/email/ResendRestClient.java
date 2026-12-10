package dev.portfolio.api.common.email;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import java.util.List;

/**
 * Cliente REST declarativo para envio transacional via Resend API.
 */
@RegisterRestClient(configKey = "resend-api")
public interface ResendRestClient {

    @POST
    @Path("/emails")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    ResendEmailResponse sendEmail(
            @HeaderParam("Authorization") String authorization,
            ResendEmailRequest request
    );

    record ResendEmailRequest(
            String from,
            List<String> to,
            String subject,
            String html,
            String reply_to
    ) {
    }

    record ResendEmailResponse(String id) {
    }
}
