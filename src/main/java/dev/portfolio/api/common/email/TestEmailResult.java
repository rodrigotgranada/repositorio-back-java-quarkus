package dev.portfolio.api.common.email;

/**
 * Resultado diagnostico do disparo manual de teste de e-mail via painel admin.
 */
public record TestEmailResult(
        EmailDeliveryStatus status,
        String detail
) {
}
