package dev.portfolio.api.modules.profile;

import dev.portfolio.api.common.util.TextSanitizer;
import dev.portfolio.api.modules.profile.dto.ProfileResponse;
import dev.portfolio.api.modules.profile.dto.ProfileSocialLinkDto;
import dev.portfolio.api.modules.profile.dto.ProfileStackItemDto;
import dev.portfolio.api.modules.profile.dto.UpsertProfileRequest;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Mapper dedicado entre {@link DeveloperProfile}, {@link ProfileSocialLink} e DTOs.
 */
@ApplicationScoped
public class ProfileMapper {

    public ProfileResponse toResponse(DeveloperProfile entity, List<ProfileSocialLink> socialLinks) {
        List<ProfileStackItemDto> stackDtos = entity.getStacks().stream()
                .map(item -> new ProfileStackItemDto(item.getCategory(), item.getName(), item.getDisplayOrder()))
                .toList();

        List<ProfileSocialLinkDto> socialDtos = socialLinks.stream()
                .map(link -> new ProfileSocialLinkDto(
                        link.getNetwork(),
                        link.getNetwork().getLabel(),
                        link.getHandle(),
                        link.getUrl(),
                        link.getDisplayOrder()
                ))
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
                socialDtos,
                entity.getUpdatedAt()
        );
    }

    public List<ProfileSocialLink> buildSocialLinks(DeveloperProfile entity, UpsertProfileRequest request) {
        if (request.socialLinks() == null) {
            return List.of();
        }
        return request.socialLinks().stream()
                .map(dto -> ProfileSocialLink.create(entity, dto.network(), dto.handle(), dto.displayOrder()))
                .toList();
    }

    public void applyRequest(
            DeveloperProfile entity,
            UpsertProfileRequest request,
            List<ProfileSocialLink> resolvedSocialLinks
    ) {
        entity.updateDetails(
                request.fullName().trim(),
                request.headline().trim(),
                request.pitch().trim(),
                request.bio().trim(),
                TextSanitizer.trimToNull(request.location()),
                request.availabilityStatus(),
                TextSanitizer.normalizeEmail(request.contactEmail())
        );

        Map<SocialNetwork, String> urlByNetwork = resolvedSocialLinks.stream()
                .collect(Collectors.toMap(
                        ProfileSocialLink::getNetwork,
                        ProfileSocialLink::getUrl,
                        (first, second) -> first
                ));

        entity.updateLinksAndMedia(
                urlByNetwork.getOrDefault(SocialNetwork.GITHUB, TextSanitizer.trimToNull(request.githubUrl())),
                urlByNetwork.getOrDefault(SocialNetwork.LINKEDIN, TextSanitizer.trimToNull(request.linkedinUrl())),
                urlByNetwork.getOrDefault(SocialNetwork.WHATSAPP, TextSanitizer.trimToNull(request.whatsappUrl())),
                urlByNetwork.getOrDefault(SocialNetwork.INSTAGRAM, TextSanitizer.trimToNull(request.instagramUrl())),
                urlByNetwork.getOrDefault(SocialNetwork.TWITTER, TextSanitizer.trimToNull(request.twitterUrl())),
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
