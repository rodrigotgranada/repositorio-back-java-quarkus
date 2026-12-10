package dev.portfolio.api.common.exception;

/**
 * Falha de autenticacao ou credenciais invalidas (HTTP 401).
 */
public class UnauthorizedException extends DomainException {

    public UnauthorizedException(String detail) {
        super(401, "Unauthorized", detail);
    }
}
