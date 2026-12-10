package dev.portfolio.api.common.util;

import dev.portfolio.api.common.exception.BusinessRuleException;

import java.util.Locale;

/**
 * Utilitarios de higienizacao de strings e bloqueio de URLs invalidas (ex: blob:).
 */
public final class TextSanitizer {

    private static final String BLOB_SCHEME = "blob:";

    private TextSanitizer() {
    }

    public static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static String normalizeEmail(String email) {
        String trimmed = trimToNull(email);
        return trimmed != null ? trimmed.toLowerCase(Locale.ROOT) : null;
    }

    public static String sanitizeMediaUrl(String url, String fieldName) {
        String cleaned = trimToNull(url);
        if (cleaned == null) {
            return null;
        }
        if (cleaned.toLowerCase(Locale.ROOT).startsWith(BLOB_SCHEME)) {
            throw new BusinessRuleException(fieldName + " cannot use a temporary blob: URL.");
        }
        return cleaned;
    }
}
