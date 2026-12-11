package dev.portfolio.api.modules.profile.dto;

import dev.portfolio.api.modules.profile.AvailabilityStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Resposta publica/administrativa do perfil profissional do autor.
 */
public record ProfileResponse(
        UUID id,
        String fullName,
        String headline,
        String pitch,
        String bio,
        String location,
        AvailabilityStatus availabilityStatus,
        String contactEmail,
        String githubUrl,
        String linkedinUrl,
        String whatsappUrl,
        String instagramUrl,
        String twitterUrl,
        String avatarUrl,
        String resumePdfUrl,
        List<ProfileStackItemDto> stacks,
        List<ProfileSocialLinkDto> socialLinks,
        Instant updatedAt
) {
}
