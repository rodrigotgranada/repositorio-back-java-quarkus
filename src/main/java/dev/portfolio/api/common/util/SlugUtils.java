package dev.portfolio.api.common.util;

import dev.portfolio.api.common.exception.BusinessRuleException;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Utilitario puro para geracao e normalizacao de slugs URL-safe.
 */
public final class SlugUtils {

    private static final Pattern NON_ASCII = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
    private static final Pattern NON_ALPHANUMERIC = Pattern.compile("[^a-z0-9]+");
    private static final Pattern EDGE_HYPHENS = Pattern.compile("^-+|-+$");

    private SlugUtils() {
    }

    public static String toSlug(String input) {
        if (input == null || input.isBlank()) {
            throw new BusinessRuleException("Slug source text cannot be blank.");
        }

        String normalized = Normalizer.normalize(input.trim(), Normalizer.Form.NFD);
        String ascii = NON_ASCII.matcher(normalized).replaceAll("").toLowerCase(Locale.ROOT);
        String dashed = NON_ALPHANUMERIC.matcher(ascii).replaceAll("-");
        String slug = EDGE_HYPHENS.matcher(dashed).replaceAll("");

        if (slug.isBlank()) {
            throw new BusinessRuleException("Generated slug cannot be blank.");
        }
        return slug;
    }
}
