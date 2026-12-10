package dev.portfolio.api.common.exception;

/**
 * Violacao de regra de negocio (HTTP 422).
 */
public class BusinessRuleException extends DomainException {

    public BusinessRuleException(String detail) {
        super(422, "Business Rule Violation", detail);
    }
}
