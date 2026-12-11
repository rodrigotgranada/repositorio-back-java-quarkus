package dev.portfolio.api.modules.profile;

import dev.portfolio.api.common.util.TextSanitizer;
import dev.portfolio.api.modules.profile.dto.ProfileResponse;
import dev.portfolio.api.modules.profile.dto.ProfileSocialLinkDto;
import dev.portfolio.api.modules.profile.dto.ProfileStackItemDto;
import dev.portfolio.api.modules.profile.dto.UpdateProfileBasicRequest;
import dev.portfolio.api.modules.profile.dto.UpdateProfileChannelsRequest;
import dev.portfolio.api.modules.profile.dto.UpdateProfileMediaRequest;
import dev.portfolio.api.modules.profile.dto.UpdateProfileStacksRequest;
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

    public List<ProfileSocialLink> buildSocialLinks(
            DeveloperProfile entity,
            List<ProfileSocialLinkDto> socialLinks
    ) {
        if (socialLinks == null) {
            return List.of();
        }
        return socialLinks.stream()
                .map(dto -> ProfileSocialLink.create(entity, dto.network(), dto.handle(), dto.displayOrder()))
                .toList();
    }

    public List<ProfileSocialLink> buildSocialLinks(DeveloperProfile entity, UpsertProfileRequest request) {
        return buildSocialLinks(entity, request.socialLinks());
    }

    public void applyBasic(DeveloperProfile entity, UpdateProfileBasicRequest request) {
        entity.updateBasicInfo(
                request.fullName().trim(),
                request.headline().trim(),
                request.pitch().trim(),
                request.bio().trim(),
                TextSanitizer.trimToNull(request.location()),
                request.availabilityStatus()
        );
    }

    public void applyChannels(
            DeveloperProfile entity,
            UpdateProfileChannelsRequest request,
            List<ProfileSocialLink> resolvedSocialLinks
    ) {
        Map<SocialNetwork, String> urlByNetwork = mapUrlsByNetwork(resolvedSocialLinks);
        entity.updateChannels(
                TextSanitizer.normalizeEmail(request.contactEmail()),
                urlByNetwork.get(SocialNetwork.GITHUB),
                urlByNetwork.get(SocialNetwork.LINKEDIN),
                urlByNetwork.get(SocialNetwork.WHATSAPP),
                urlByNetwork.get(SocialNetwork.INSTAGRAM),
                urlByNetwork.get(SocialNetwork.TWITTER)
        );
    }

    public void applyMedia(DeveloperProfile entity, UpdateProfileMediaRequest request) {
        entity.updateMedia(
                TextSanitizer.sanitizeMediaUrl(request.avatarUrl(), "avatarUrl"),
                TextSanitizer.sanitizeMediaUrl(request.resumePdfUrl(), "resumePdfUrl")
        );
    }

    public void applyStacks(DeveloperProfile entity, UpdateProfileStacksRequest request) {
        replaceStacksFromDtos(entity, request.stacks());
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

        Map<SocialNetwork, String> urlByNetwork = mapUrlsByNetwork(resolvedSocialLinks);

        entity.updateLinksAndMedia(
                urlByNetwork.getOrDefault(SocialNetwork.GITHUB, TextSanitizer.trimToNull(request.githubUrl())),
                urlByNetwork.getOrDefault(SocialNetwork.LINKEDIN, TextSanitizer.trimToNull(request.linkedinUrl())),
                urlByNetwork.getOrDefault(SocialNetwork.WHATSAPP, TextSanitizer.trimToNull(request.whatsappUrl())),
                urlByNetwork.getOrDefault(SocialNetwork.INSTAGRAM, TextSanitizer.trimToNull(request.instagramUrl())),
                urlByNetwork.getOrDefault(SocialNetwork.TWITTER, TextSanitizer.trimToNull(request.twitterUrl())),
                TextSanitizer.sanitizeMediaUrl(request.avatarUrl(), "avatarUrl"),
                TextSanitizer.sanitizeMediaUrl(request.resumePdfUrl(), "resumePdfUrl")
        );

        replaceStacksFromDtos(entity, request.stacks());
    }

    private Map<SocialNetwork, String> mapUrlsByNetwork(List<ProfileSocialLink> resolvedSocialLinks) {
        return resolvedSocialLinks.stream()
                .collect(Collectors.toMap(
                        ProfileSocialLink::getNetwork,
                        ProfileSocialLink::getUrl,
                        (first, second) -> first
                ));
    }

    private void replaceStacksFromDtos(DeveloperProfile entity, List<ProfileStackItemDto> stacks) {
        List<ProfileStackItem> items = stacks == null
                ? List.of()
                : stacks.stream()
                        .map(dto -> ProfileStackItem.create(entity, dto.category(), dto.name(), dto.displayOrder()))
                        .toList();
        entity.replaceStacks(items);
    }
}
