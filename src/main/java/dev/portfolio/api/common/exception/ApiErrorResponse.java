package dev.portfolio.api.common.exception;

import java.time.Instant;

/**
 * Payload padronizado para respostas de erro da API.
 */
public record ApiErrorResponse(
        int status,
        String title,
        String detail,
        String correlationId,
        Instant timestamp
) {
}
