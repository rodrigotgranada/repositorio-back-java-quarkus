package dev.portfolio.api.common.email;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

import java.util.List;
import java.util.Optional;

/**
 * Servico de notificacao por e-mail via Resend com tolerancia a falhas.
 */
@ApplicationScoped
public class EmailNotificationService {

    private static final Logger LOG = Logger.getLogger(EmailNotificationService.class);

    @Inject
    @RestClient
    ResendRestClient resendClient;

    @ConfigProperty(name = "portfolio.email.enabled", defaultValue = "false")
    boolean emailEnabled;

    @ConfigProperty(name = "portfolio.email.resend.api-key")
    Optional<String> resendApiKey;

    @ConfigProperty(name = "portfolio.email.from", defaultValue = "Portfolio <onboarding@resend.dev>")
    String fromEmail;

    @ConfigProperty(name = "portfolio.email.to")
    Optional<String> destinationEmail;

    @Timeout(5000)
    @Retry(maxRetries = 2, delay = 1000)
    @Fallback(fallbackMethod = "onEmailFallback")
    public EmailDeliveryStatus sendContactNotification(ContactEmailPayload payload) {
        if (!emailEnabled) {
            LOG.infof("Email delivery disabled; skipping notification for contactId=%s", payload.contactId());
            return EmailDeliveryStatus.SKIPPED;
        }

        String apiKey = resendApiKey.filter(s -> !s.isBlank()).orElse("");
        String to = destinationEmail.filter(s -> !s.isBlank()).orElse("");
        if (apiKey.isBlank() || to.isBlank()) {
            LOG.warnf("Resend API key or destination email not configured; skipping contactId=%s", payload.contactId());
            return EmailDeliveryStatus.SKIPPED;
        }

        ResendRestClient.ResendEmailRequest request = new ResendRestClient.ResendEmailRequest(
                fromEmail,
                List.of(to),
                "[Portfolio] " + payload.subject(),
                buildHtmlBody(payload),
                payload.senderEmail()
        );
        ResendRestClient.ResendEmailResponse response = resendClient.sendEmail("Bearer " + apiKey, request);
        LOG.infof("Contact email delivered via Resend id=%s contactId=%s",
                response != null ? response.id() : "unknown", payload.contactId());
        return EmailDeliveryStatus.SENT;
    }

    EmailDeliveryStatus onEmailFallback(ContactEmailPayload payload, Throwable cause) {
        LOG.warnf(cause, "Resend email fallback triggered for contactId=%s", payload.contactId());
        return EmailDeliveryStatus.FAILED;
    }

    private String buildHtmlBody(ContactEmailPayload payload) {
        return """
                <h2>Nova mensagem recebida pelo Portfolio</h2>
                <p><strong>Nome:</strong> %s</p>
                <p><strong>E-mail:</strong> %s</p>
                <p><strong>Assunto:</strong> %s</p>
                <hr/>
                <p>%s</p>
                """.formatted(
                escapeHtml(payload.senderName()),
                escapeHtml(payload.senderEmail()),
                escapeHtml(payload.subject()),
                escapeHtml(payload.message()).replace("\n", "<br/>")
        );
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
