package dev.portfolio.api;

import dev.portfolio.api.common.security.PasswordHasher;
import dev.portfolio.api.common.security.RateLimitFilter;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SecurityUnitTest {

    @Test
    void passwordHasherShouldHashAndVerifySafely() {
        PasswordHasher hasher = new PasswordHasher();
        String hash = hasher.hash("MySecret@123");

        assertTrue(hasher.verify("MySecret@123", hash));
        assertFalse(hasher.verify("WrongPass", hash));
        assertFalse(hasher.verify("MySecret@123", null));
        assertThrows(IllegalArgumentException.class, () -> hasher.hash("  "));
    }

    @Test
    void rateLimitFilterShouldAbortAfterThresholdOnSensitivePostRoutes() throws Exception {
        RateLimitFilter filter = new RateLimitFilter();
        setField(filter, "authLoginMaxRequests", 2);
        setField(filter, "authLoginWindowSeconds", 60L);

        ContainerRequestContext ctx1 = mockRequest("POST", "/public/contact", "10.0.0.1");
        filter.filter(ctx1);
        verify(ctx1, never()).abortWith(org.mockito.ArgumentMatchers.any());

        ContainerRequestContext ctx2 = mockRequest("POST", "/public/contact", "10.0.0.1");
        filter.filter(ctx2);
        verify(ctx2, never()).abortWith(org.mockito.ArgumentMatchers.any());

        ContainerRequestContext ctx3 = mockRequest("POST", "/public/contact", "10.0.0.1");
        filter.filter(ctx3);
        ArgumentCaptor<Response> captor = ArgumentCaptor.forClass(Response.class);
        verify(ctx3).abortWith(captor.capture());
        assertEquals(429, captor.getValue().getStatus());
    }

    private ContainerRequestContext mockRequest(String method, String path, String ip) {
        ContainerRequestContext ctx = mock(ContainerRequestContext.class);
        UriInfo uriInfo = mock(UriInfo.class);
        when(ctx.getMethod()).thenReturn(method);
        when(ctx.getUriInfo()).thenReturn(uriInfo);
        when(uriInfo.getPath()).thenReturn(path);
        when(ctx.getHeaderString("X-Forwarded-For")).thenReturn(ip);
        return ctx;
    }

    private void setField(Object target, String name, Object value) throws ReflectiveOperationException {
        var field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }
}
