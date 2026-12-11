package dev.portfolio.api.modules.profile.dto;

import dev.portfolio.api.modules.profile.AvailabilityStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Payload de criacao ou atualizacao do perfil profissional.
 */
public record UpsertProfileRequest(
        @NotBlank(message = "Full name is required")
        @Size(max = 120)
        String fullName,

        @NotBlank(message = "Headline is required")
        @Size(max = 180)
        String headline,

        @NotBlank(message = "Pitch is required")
        String pitch,

        @NotBlank(message = "Bio is required")
        String bio,

        @Size(max = 120)
        String location,

        @NotNull(message = "Availability status is required")
        AvailabilityStatus availabilityStatus,

        @NotBlank(message = "Contact email is required")
        @Email(message = "Contact email must be valid")
        @Size(max = 160)
        String contactEmail,

        @Size(max = 255)
        String githubUrl,

        @Size(max = 255)
        String linkedinUrl,

        @Size(max = 255)
        String whatsappUrl,

        @Size(max = 255)
        String instagramUrl,

        @Size(max = 255)
        String twitterUrl,

        @Size(max = 500)
        String avatarUrl,

        @Size(max = 500)
        String resumePdfUrl,

        List<@Valid ProfileStackItemDto> stacks,

        List<@Valid ProfileSocialLinkDto> socialLinks
) {
}
