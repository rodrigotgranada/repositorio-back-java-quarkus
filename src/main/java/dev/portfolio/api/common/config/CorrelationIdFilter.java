package dev.portfolio.api.common.config;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.MDC;

import java.util.UUID;

/**
 * Garante a propagacao e rastreabilidade do header {@code x-correlation-id}
 * entre requisicoes HTTP, respostas e logs estruturados via MDC.
 */
@Provider
@Priority(Priorities.AUTHENTICATION - 100)
public class CorrelationIdFilter implements ContainerRequestFilter, ContainerResponseFilter {

    public static final String CORRELATION_ID_HEADER = "x-correlation-id";
    public static final String MDC_KEY = "correlationId";
    private static final String REQUEST_PROPERTY = CorrelationIdFilter.class.getName() + ".correlationId";

    @Override
    public void filter(ContainerRequestContext requestContext) {
        String incoming = requestContext.getHeaderString(CORRELATION_ID_HEADER);
        String correlationId = (incoming != null && !incoming.isBlank())
                ? incoming.trim()
                : UUID.randomUUID().toString();

        requestContext.setProperty(REQUEST_PROPERTY, correlationId);
        MDC.put(MDC_KEY, correlationId);
    }

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) {
        Object prop = requestContext.getProperty(REQUEST_PROPERTY);
        String correlationId = prop instanceof String s && !s.isBlank() ? s : currentCorrelationId();

        if (correlationId != null && !correlationId.isBlank()) {
            responseContext.getHeaders().putSingle(CORRELATION_ID_HEADER, correlationId);
        }
        MDC.remove(MDC_KEY);
    }

    public static String currentCorrelationId() {
        Object value = MDC.get(MDC_KEY);
        return value != null ? value.toString() : "unknown";
    }
}
