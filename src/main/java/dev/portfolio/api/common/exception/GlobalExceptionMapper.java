package dev.portfolio.api.common.exception;

import dev.portfolio.api.common.config.CorrelationIdFilter;
import io.quarkus.security.ForbiddenException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ValidationException;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import java.time.Instant;
import java.util.stream.Collectors;

/**
 * Mapeador global de excecoes via {@link ServerExceptionMapper} garantindo
 * payload uniforme sem vazar stacktraces.
 */
@ApplicationScoped
public class GlobalExceptionMapper {

    private static final Logger LOG = Logger.getLogger(GlobalExceptionMapper.class);

    @ServerExceptionMapper
    public Response handleDomain(DomainException exception) {
        return buildResponse(exception.getStatus(), exception.getTitle(), exception.getMessage());
    }

    @ServerExceptionMapper(priority = Priorities.USER)
    public Response handleConstraintViolation(ConstraintViolationException exception) {
        return buildResponse(400, "Validation Error", formatViolations(exception));
    }

    @ServerExceptionMapper(priority = Priorities.USER)
    public Response handleValidation(ValidationException exception) {
        if (exception instanceof ConstraintViolationException cve) {
            return handleConstraintViolation(cve);
        }
        return buildResponse(400, "Validation Error", exception.getMessage());
    }

    @ServerExceptionMapper
    public Response handleUnauthorized(io.quarkus.security.UnauthorizedException exception) {
        return buildResponse(401, "Unauthorized", "Authentication is required to access this resource.");
    }

    @ServerExceptionMapper
    public Response handleForbidden(ForbiddenException exception) {
        return buildResponse(403, "Forbidden", "You do not have permission to perform this action.");
    }

    @ServerExceptionMapper
    public Response handleWebApplication(WebApplicationException exception) {
        int status = exception.getResponse() != null ? exception.getResponse().getStatus() : 500;
        String title = resolveHttpTitle(status);
        String detail = exception.getMessage() != null && !exception.getMessage().isBlank()
                ? exception.getMessage()
                : title;
        return buildResponse(status, title, detail);
    }

    @ServerExceptionMapper
    public Response handleUnexpected(Throwable exception) {
        String correlationId = CorrelationIdFilter.currentCorrelationId();
        LOG.errorf(exception, "Unhandled error processing request [correlationId=%s]", correlationId);
        return buildResponse(500, "Internal Server Error", "An unexpected error occurred.");
    }

    private Response buildResponse(int status, String title, String detail) {
        ApiErrorResponse error = new ApiErrorResponse(
                status,
                title,
                detail,
                CorrelationIdFilter.currentCorrelationId(),
                Instant.now()
        );
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON_TYPE)
                .entity(error)
                .build();
    }

    private String formatViolations(ConstraintViolationException exception) {
        return exception.getConstraintViolations().stream()
                .map(this::formatViolation)
                .sorted()
                .collect(Collectors.joining("; "));
    }

    private String formatViolation(ConstraintViolation<?> violation) {
        String path = violation.getPropertyPath() != null ? violation.getPropertyPath().toString() : "field";
        int lastDot = path.lastIndexOf('.');
        String field = lastDot >= 0 ? path.substring(lastDot + 1) : path;
        return field + ": " + violation.getMessage();
    }

    private String resolveHttpTitle(int status) {
        Response.Status httpStatus = Response.Status.fromStatusCode(status);
        return httpStatus != null ? httpStatus.getReasonPhrase() : "HTTP Error";
    }
}
