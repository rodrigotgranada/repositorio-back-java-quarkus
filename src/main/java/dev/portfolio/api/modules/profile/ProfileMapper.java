package dev.portfolio.api.modules.profile;

import dev.portfolio.api.common.util.TextSanitizer;
import dev.portfolio.api.modules.profile.dto.ProfileResponse;
import dev.portfolio.api.modules.profile.dto.ProfileStackItemDto;
import dev.portfolio.api.modules.profile.dto.UpsertProfileRequest;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

/**
 * Mapper dedicado entre {@link DeveloperProfile} e DTOs de resposta/entrada.
 */
@ApplicationScoped
public class ProfileMapper {

    public ProfileResponse toResponse(DeveloperProfile entity) {
        List<ProfileStackItemDto> stackDtos = entity.getStacks().stream()
                .map(item -> new ProfileStackItemDto(item.getCategory(), item.getName(), item.getDisplayOrder()))
                .toList();

        return new ProfileResponse(
                entity.getId(),
                entity.getFullName(),
                entity.getHeadline(),
                entity.getPitch(),
                entity.getBio(),
                entity.getLocation(),
                entity.getAvailabilityStatus(),
                entity.getContactEmail(),
                entity.getGithubUrl(),
                entity.getLinkedinUrl(),
                entity.getWhatsappUrl(),
                entity.getInstagramUrl(),
                entity.getTwitterUrl(),
                entity.getAvatarUrl(),
                entity.getResumePdfUrl(),
                stackDtos,
                entity.getUpdatedAt()
        );
    }

    public void applyRequest(DeveloperProfile entity, UpsertProfileRequest request) {
        entity.updateDetails(
                request.fullName().trim(),
                request.headline().trim(),
                request.pitch().trim(),
                request.bio().trim(),
                TextSanitizer.trimToNull(request.location()),
                request.availabilityStatus(),
                TextSanitizer.normalizeEmail(request.contactEmail())
        );

        entity.updateLinksAndMedia(
                TextSanitizer.trimToNull(request.githubUrl()),
                TextSanitizer.trimToNull(request.linkedinUrl()),
                TextSanitizer.trimToNull(request.whatsappUrl()),
                TextSanitizer.trimToNull(request.instagramUrl()),
                TextSanitizer.trimToNull(request.twitterUrl()),
                TextSanitizer.sanitizeMediaUrl(request.avatarUrl(), "avatarUrl"),
                TextSanitizer.sanitizeMediaUrl(request.resumePdfUrl(), "resumePdfUrl")
        );

        List<ProfileStackItem> items = request.stacks() == null
                ? List.of()
                : request.stacks().stream()
                        .map(dto -> ProfileStackItem.create(entity, dto.category(), dto.name(), dto.displayOrder()))
                        .toList();
        entity.replaceStacks(items);
    }
}
