package dev.portfolio.api.common.email;

import dev.portfolio.api.common.config.ContactDestinationFallbackProvider;
import dev.portfolio.api.common.config.DestinationEmailResolver;
import dev.portfolio.api.common.config.RuntimeSettings;
import dev.portfolio.api.common.config.RuntimeSettingsProvider;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

import java.util.List;
import java.util.Optional;

/**
 * Servico de notificacao por e-mail via Resend com configuracao dinamica e tolerancia a falhas.
 */
@ApplicationScoped
public class EmailNotificationService {

    private static final Logger LOG = Logger.getLogger(EmailNotificationService.class);

    @Inject
    @RestClient
    ResendRestClient resendClient;

    @Inject
    RuntimeSettingsProvider settingsProvider;

    @Inject
    Instance<ContactDestinationFallbackProvider> destinationFallbackProvider;

    @ConfigProperty(name = "portfolio.email.resend.api-key")
    Optional<String> resendApiKey;

    @Timeout(5000)
    @Retry(maxRetries = 2, delay = 1000)
    @Fallback(fallbackMethod = "onEmailFallback")
    public EmailDeliveryStatus sendContactNotification(ContactEmailPayload payload) {
        RuntimeSettings settings = settingsProvider.current();
        if (!settings.emailEnabled()) {
            LOG.infof("Email delivery disabled; skipping notification for contactId=%s", payload.contactId());
            return EmailDeliveryStatus.SKIPPED;
        }

        String apiKey = resendApiKey.filter(s -> !s.isBlank()).orElse("");
        String to = DestinationEmailResolver.resolve(settings, destinationFallbackProvider);
        if (apiKey.isBlank() || to.isBlank()) {
            LOG.warnf("Resend API key or destination email not configured; skipping contactId=%s", payload.contactId());
            return EmailDeliveryStatus.SKIPPED;
        }

        ResendRestClient.ResendEmailRequest request = new ResendRestClient.ResendEmailRequest(
                settings.emailFrom(),
                List.of(to),
                "[Portfolio] " + payload.subject(),
                buildHtmlBody(payload),
                payload.senderEmail()
        );
        ResendRestClient.ResendEmailResponse response = resendClient.sendEmail("Bearer " + apiKey, request);
        LOG.infof("Contact email delivered via Resend id=%s contactId=%s to=%s",
                response != null ? response.id() : "unknown", payload.contactId(), to);
        return EmailDeliveryStatus.SENT;
    }

    EmailDeliveryStatus onEmailFallback(ContactEmailPayload payload, Throwable cause) {
        LOG.warnf(cause, "Resend email fallback triggered for contactId=%s", payload.contactId());
        return EmailDeliveryStatus.FAILED;
    }

    public TestEmailResult sendTestEmail() {
        RuntimeSettings settings = settingsProvider.current();
        if (!settings.emailEnabled()) {
            return new TestEmailResult(EmailDeliveryStatus.SKIPPED, "Email delivery is disabled in settings.");
        }
        String apiKey = resendApiKey.filter(s -> !s.isBlank()).orElse("");
        if (apiKey.isBlank()) {
            return new TestEmailResult(EmailDeliveryStatus.SKIPPED, "RESEND_API_KEY is not configured.");
        }
        String to = DestinationEmailResolver.resolve(settings, destinationFallbackProvider);
        if (to.isBlank()) {
            return new TestEmailResult(EmailDeliveryStatus.SKIPPED, "Destination email (emailTo) is empty.");
        }

        try {
            ResendRestClient.ResendEmailRequest request = new ResendRestClient.ResendEmailRequest(
                    settings.emailFrom(),
                    List.of(to),
                    "[Portfolio] Teste de notificacao por e-mail",
                    "<p>Integracao com Resend ativa e respondendo corretamente.</p>",
                    to
            );
            ResendRestClient.ResendEmailResponse response = resendClient.sendEmail("Bearer " + apiKey, request);
            String emailId = response != null && response.id() != null ? response.id() : "ok";
            return new TestEmailResult(EmailDeliveryStatus.SENT, "Test email delivered to " + to + " (id=" + emailId + ").");
        } catch (WebApplicationException ex) {
            int code = ex.getResponse() != null ? ex.getResponse().getStatus() : 502;
            LOG.warnf(ex, "Resend returned HTTP %d on test email", code);
            return new TestEmailResult(EmailDeliveryStatus.FAILED, "Resend rejected request with HTTP " + code + ".");
        } catch (Exception ex) {
            LOG.warnf(ex, "Unexpected failure sending Resend test email");
            return new TestEmailResult(EmailDeliveryStatus.FAILED, "Failed to reach Resend API.");
        }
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
