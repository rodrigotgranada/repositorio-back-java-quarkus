package dev.portfolio.api.modules.profile;

import dev.portfolio.api.common.config.ContactDestinationFallbackProvider;
import dev.portfolio.api.common.exception.NotFoundException;
import dev.portfolio.api.common.util.TextSanitizer;
import dev.portfolio.api.modules.profile.dto.ProfileResponse;
import dev.portfolio.api.modules.profile.dto.UpdateProfileBasicRequest;
import dev.portfolio.api.modules.profile.dto.UpdateProfileChannelsRequest;
import dev.portfolio.api.modules.profile.dto.UpdateProfileMediaRequest;
import dev.portfolio.api.modules.profile.dto.UpdateProfileStacksRequest;
import dev.portfolio.api.modules.profile.dto.UpsertProfileRequest;
import io.quarkus.cache.CacheInvalidateAll;
import io.quarkus.cache.CacheResult;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Regras de negocio e cache do perfil profissional.
 */
@ApplicationScoped
public class ProfileService implements ContactDestinationFallbackProvider {

    @Inject
    ProfileRepository repository;

    @Inject
    ProfileSocialLinkRepository socialLinkRepository;

    @Inject
    ProfileMapper mapper;

    @Override
    public Optional<String> findProfileContactEmail() {
        return repository.findCurrentWithStacks()
                .map(DeveloperProfile::getContactEmail)
                .map(TextSanitizer::trimToNull);
    }

    @CacheResult(cacheName = "public-profile")
    public ProfileResponse getPublicProfile() {
        return getProfile();
    }

    public ProfileResponse getAdminProfile() {
        return getProfile();
    }

    @Transactional
    @CacheInvalidateAll(cacheName = "public-profile")
    public ProfileResponse upsertProfile(UpsertProfileRequest request) {
        DeveloperProfile profile = findOrCreateProfile();
        List<ProfileSocialLink> newLinks = mapper.buildSocialLinks(profile, request.socialLinks());
        mapper.applyRequest(profile, request, newLinks);
        repository.persist(profile);
        replaceSocialLinks(profile, newLinks);
        return mapper.toResponse(profile, newLinks);
    }

    @Transactional
    @CacheInvalidateAll(cacheName = "public-profile")
    public ProfileResponse updateBasicInfo(UpdateProfileBasicRequest request) {
        DeveloperProfile profile = findOrCreateProfile();
        mapper.applyBasic(profile, request);
        repository.persist(profile);
        return mapper.toResponse(profile, socialLinkRepository.findByProfileIdOrdered(profile.getId()));
    }

    @Transactional
    @CacheInvalidateAll(cacheName = "public-profile")
    public ProfileResponse updateChannels(UpdateProfileChannelsRequest request) {
        DeveloperProfile profile = findOrCreateProfile();
        List<ProfileSocialLink> newLinks = mapper.buildSocialLinks(profile, request.socialLinks());
        mapper.applyChannels(profile, request, newLinks);
        repository.persist(profile);
        replaceSocialLinks(profile, newLinks);
        return mapper.toResponse(profile, newLinks);
    }

    @Transactional
    @CacheInvalidateAll(cacheName = "public-profile")
    public ProfileResponse updateMedia(UpdateProfileMediaRequest request) {
        DeveloperProfile profile = findOrCreateProfile();
        mapper.applyMedia(profile, request);
        repository.persist(profile);
        return mapper.toResponse(profile, socialLinkRepository.findByProfileIdOrdered(profile.getId()));
    }

    @Transactional
    @CacheInvalidateAll(cacheName = "public-profile")
    public ProfileResponse updateStacks(UpdateProfileStacksRequest request) {
        DeveloperProfile profile = findOrCreateProfile();
        mapper.applyStacks(profile, request);
        repository.persist(profile);
        return mapper.toResponse(profile, socialLinkRepository.findByProfileIdOrdered(profile.getId()));
    }

    private DeveloperProfile findOrCreateProfile() {
        return repository.findCurrentWithStacks()
                .orElseGet(DeveloperProfile::createEmpty);
    }

    private void replaceSocialLinks(DeveloperProfile profile, List<ProfileSocialLink> newLinks) {
        socialLinkRepository.deleteByProfileId(profile.getId());
        for (ProfileSocialLink link : newLinks) {
            socialLinkRepository.persist(link);
        }
    }

    private ProfileResponse getProfile() {
        DeveloperProfile profile = repository.findCurrentWithStacks()
                .orElseThrow(() -> new NotFoundException("Developer profile has not been configured yet."));
        List<ProfileSocialLink> socialLinks = socialLinkRepository.findByProfileIdOrdered(profile.getId());
        return mapper.toResponse(profile, socialLinks);
    }
}
