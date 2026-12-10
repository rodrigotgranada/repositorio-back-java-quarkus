package dev.portfolio.api.common.exception;

/**
 * Recurso nao encontrado (HTTP 404).
 */
public class NotFoundException extends DomainException {

    public NotFoundException(String detail) {
        super(404, "Resource Not Found", detail);
    }
}
