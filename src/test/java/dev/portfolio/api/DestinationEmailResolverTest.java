package dev.portfolio.api;

import dev.portfolio.api.common.config.ContactDestinationFallbackProvider;
import dev.portfolio.api.common.config.DestinationEmailResolver;
import dev.portfolio.api.common.config.RuntimeSettings;
import jakarta.enterprise.inject.Instance;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DestinationEmailResolverTest {

    @Test
    void shouldPreferConfiguredEmailToAndFallbackToProfileWhenBlank() {
        RuntimeSettings configured = buildSettings("direct@portfolio.dev");
        @SuppressWarnings("unchecked")
        Instance<ContactDestinationFallbackProvider> fallback = mock(Instance.class);
        when(fallback.isResolvable()).thenReturn(true);
        when(fallback.get()).thenReturn(() -> Optional.of("profile@portfolio.dev"));

        assertEquals("direct@portfolio.dev", DestinationEmailResolver.resolve(configured, fallback));

        RuntimeSettings blankEmailTo = buildSettings("   ");
        assertEquals("profile@portfolio.dev", DestinationEmailResolver.resolve(blankEmailTo, fallback));
        assertEquals("", DestinationEmailResolver.resolve(blankEmailTo, null));
    }

    private RuntimeSettings buildSettings(String emailTo) {
        return new RuntimeSettings(
                true,
                "Portfolio <onboarding@resend.dev>",
                emailTo,
                "local",
                null,
                "portfolio",
                "/public/media",
                true,
                true,
                true,
                true,
                true
        );
    }
}
