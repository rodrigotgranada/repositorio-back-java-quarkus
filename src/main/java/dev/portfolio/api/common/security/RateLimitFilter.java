package dev.portfolio.api.common.security;

import dev.portfolio.api.common.config.CorrelationIdFilter;
import dev.portfolio.api.common.exception.ApiErrorResponse;
import io.vertx.core.http.HttpServerRequest;
import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.ws.rs.HttpMethod;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Rate limiter em memoria por IP para rotas publicas sensiveis (login e contato).
 */
@Provider
@Priority(Priorities.AUTHENTICATION - 50)
public class RateLimitFilter implements ContainerRequestFilter {

    private static final int MAX_TRACKED_KEYS = 5_000;

    private final Map<String, WindowCounter> counters = new ConcurrentHashMap<>();

    @Inject
    @ConfigProperty(name = "portfolio.rate-limit.auth-login.max-requests", defaultValue = "15")
    int authLoginMaxRequests;

    @Inject
    @ConfigProperty(name = "portfolio.rate-limit.auth-login.window-seconds", defaultValue = "60")
    long authLoginWindowSeconds;

    @Context
    HttpServerRequest httpRequest;

    @Override
    public void filter(ContainerRequestContext requestContext) {
        if (!HttpMethod.POST.equalsIgnoreCase(requestContext.getMethod())) {
            return;
        }

        String path = normalizePath(requestContext.getUriInfo().getPath());
        if (!"/auth/login".equals(path) && !"/auth/google".equals(path) && !"/public/contact".equals(path)) {
            return;
        }

        String clientKey = resolveClientIp(requestContext) + ":" + path;
        long nowSeconds = Instant.now().getEpochSecond();

        if (counters.size() > MAX_TRACKED_KEYS) {
            evictExpired(nowSeconds);
        }

        WindowCounter counter = counters.compute(clientKey, (key, existing) -> {
            if (existing == null || nowSeconds - existing.windowStartEpochSeconds >= authLoginWindowSeconds) {
                return new WindowCounter(nowSeconds, new AtomicInteger(1));
            }
            existing.count.incrementAndGet();
            return existing;
        });

        if (counter.count.get() > authLoginMaxRequests) {
            ApiErrorResponse error = new ApiErrorResponse(
                    429,
                    "Too Many Requests",
                    "Rate limit exceeded. Please try again later.",
                    CorrelationIdFilter.currentCorrelationId(),
                    Instant.now()
            );
            requestContext.abortWith(
                    Response.status(429)
                            .type(MediaType.APPLICATION_JSON_TYPE)
                            .entity(error)
                            .build()
            );
        }
    }

    private String normalizePath(String rawPath) {
        if (rawPath == null || rawPath.isBlank()) {
            return "/";
        }
        return rawPath.startsWith("/") ? rawPath : "/" + rawPath;
    }

    private String resolveClientIp(ContainerRequestContext requestContext) {
        String forwarded = requestContext.getHeaderString("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            int commaIdx = forwarded.indexOf(',');
            return (commaIdx > 0 ? forwarded.substring(0, commaIdx) : forwarded).trim();
        }
        if (httpRequest != null && httpRequest.remoteAddress() != null) {
            return httpRequest.remoteAddress().host();
        }
        return "unknown";
    }

    private void evictExpired(long nowSeconds) {
        counters.entrySet().removeIf(entry ->
                nowSeconds - entry.getValue().windowStartEpochSeconds >= authLoginWindowSeconds);
    }

    private record WindowCounter(long windowStartEpochSeconds, AtomicInteger count) {
    }
}
