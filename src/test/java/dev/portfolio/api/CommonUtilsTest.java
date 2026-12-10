package dev.portfolio.api;

import dev.portfolio.api.common.exception.BusinessRuleException;
import dev.portfolio.api.common.util.DateTimeUtils;
import dev.portfolio.api.common.util.PageResponse;
import dev.portfolio.api.common.util.SlugUtils;
import dev.portfolio.api.common.util.TextSanitizer;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CommonUtilsTest {

    @Test
    void dateTimeUtilsShouldValidateRangesAndFormatUtc() {
        Instant start = Instant.parse("2025-01-01T00:00:00Z");
        Instant end = Instant.parse("2025-12-01T00:00:00Z");

        assertNotNull(DateTimeUtils.nowUtc());
        assertEquals("2025-01-01T00:00:00Z", DateTimeUtils.formatIsoUtc(start));
        assertNull(DateTimeUtils.formatIsoUtc(null));
        DateTimeUtils.requireValidRange(start, end);

        assertThrows(BusinessRuleException.class, () -> DateTimeUtils.requireValidRange(null, end));
        assertThrows(BusinessRuleException.class, () -> DateTimeUtils.requireValidRange(end, start));
    }

    @Test
    void slugUtilsShouldNormalizeAccentsAndRejectBlank() {
        assertEquals("portal-esporte-clube-pelotas", SlugUtils.toSlug("Portal Esporte Clube Pelotas!"));
        assertEquals("api-gestao-financeira-v2", SlugUtils.toSlug("  API Gestão Financeira v2  "));

        assertThrows(BusinessRuleException.class, () -> SlugUtils.toSlug("   "));
        assertThrows(BusinessRuleException.class, () -> SlugUtils.toSlug("!!!"));
    }

    @Test
    void textSanitizerShouldTrimNormalizeEmailAndRejectBlobUrls() {
        assertNull(TextSanitizer.trimToNull("   "));
        assertEquals("hello", TextSanitizer.trimToNull("  hello  "));
        assertEquals("user@example.com", TextSanitizer.normalizeEmail("  USER@Example.COM "));
        assertEquals("https://cdn.example.com/img.png",
                TextSanitizer.sanitizeMediaUrl(" https://cdn.example.com/img.png ", "coverImageUrl"));

        assertThrows(BusinessRuleException.class,
                () -> TextSanitizer.sanitizeMediaUrl("blob:http://localhost:3000/abc", "coverImageUrl"));
    }

    @Test
    void pageResponseShouldComputeTotalPagesSafely() {
        PageResponse<String> page = PageResponse.of(List.of("a", "b"), 0, 2, 5);
        assertEquals(3, page.totalPages());
        assertEquals(2, page.items().size());
        assertThrows(UnsupportedOperationException.class, () -> page.items().add("c"));
    }
}
