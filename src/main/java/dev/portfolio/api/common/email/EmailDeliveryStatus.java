package dev.portfolio.api.common.email;

/**
 * Status do disparo transacional de e-mail para uma mensagem de contato.
 */
public enum EmailDeliveryStatus {
    PENDING,
    SENT,
    SKIPPED,
    FAILED
}
