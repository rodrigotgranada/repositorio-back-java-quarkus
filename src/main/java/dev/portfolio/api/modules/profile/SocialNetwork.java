package dev.portfolio.api.modules.profile;

import dev.portfolio.api.common.exception.BusinessRuleException;

import java.util.Locale;

/**
 * Redes sociais suportadas no perfil com dominio base fixo e construcao segura da URL final.
 */
public enum SocialNetwork {
    GITHUB("GitHub", "https://github.com/"),
    LINKEDIN("LinkedIn", "https://linkedin.com/in/"),
    WHATSAPP("WhatsApp", "https://wa.me/"),
    INSTAGRAM("Instagram", "https://instagram.com/"),
    TWITTER("Twitter / X", "https://x.com/"),
    YOUTUBE("YouTube", "https://youtube.com/@"),
    WEBSITE("Site / Outro", "https://");

    private final String label;
    private final String baseUrl;

    SocialNetwork(String label, String baseUrl) {
        this.label = label;
        this.baseUrl = baseUrl;
    }

    public String getLabel() {
        return label;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public String normalizeHandle(String rawInput) {
        if (rawInput == null || rawInput.isBlank()) {
            throw new BusinessRuleException("Social link handle is required.");
        }
        String trimmed = rawInput.trim();
        return switch (this) {
            case WHATSAPP -> normalizeDigits(trimmed);
            case WEBSITE -> normalizeWebsiteInput(trimmed);
            case GITHUB, LINKEDIN, INSTAGRAM, TWITTER, YOUTUBE -> normalizeUsername(trimmed);
        };
    }

    public String buildUrl(String normalizedHandle) {
        if (this == WEBSITE) {
            return normalizedHandle;
        }
        return baseUrl + normalizedHandle;
    }

    private String normalizeDigits(String input) {
        String digits = input.replaceAll("[^0-9]", "");
        if (digits.isBlank()) {
            throw new BusinessRuleException("WhatsApp number must contain digits.");
        }
        return digits;
    }

    private String normalizeWebsiteInput(String input) {
        String lower = input.toLowerCase(Locale.ROOT);
        if (lower.startsWith("javascript:") || lower.startsWith("data:") || lower.startsWith("blob:")) {
            throw new BusinessRuleException("Invalid website URL scheme.");
        }
        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            return input;
        }
        return "https://" + input.replaceAll("^/+", "");
    }

    private String normalizeUsername(String input) {
        String cleaned = stripKnownPrefix(input);
        cleaned = cleaned.replaceAll("^[@/]+", "").replaceAll("/+$", "");
        if (cleaned.isBlank()) {
            throw new BusinessRuleException("Social username cannot be blank.");
        }
        return cleaned;
    }

    private String stripKnownPrefix(String input) {
        String withoutScheme = input.replaceFirst("(?i)^https?://(www\\.)?", "");
        String domainPrefix = baseUrl.replaceFirst("(?i)^https?://", "").replace("@", "");
        if (withoutScheme.toLowerCase(Locale.ROOT).startsWith(domainPrefix)) {
            return withoutScheme.substring(domainPrefix.length());
        }
        if (this == TWITTER && withoutScheme.toLowerCase(Locale.ROOT).startsWith("twitter.com/")) {
            return withoutScheme.substring("twitter.com/".length());
        }
        return withoutScheme.startsWith("github.com")
                || withoutScheme.startsWith("linkedin.com")
                || withoutScheme.startsWith("instagram.com")
                || withoutScheme.startsWith("youtube.com")
                ? withoutScheme.substring(withoutScheme.indexOf('/') + 1)
                : input;
    }
}
