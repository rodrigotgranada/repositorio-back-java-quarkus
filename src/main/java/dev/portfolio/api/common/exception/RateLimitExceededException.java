package dev.portfolio.api.common.exception;

/**
 * Limite de requisicoes excedido (HTTP 429).
 */
public class RateLimitExceededException extends DomainException {

    public RateLimitExceededException(String detail) {
        super(429, "Too Many Requests", detail);
    }
}
