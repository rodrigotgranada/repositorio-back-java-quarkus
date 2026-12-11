package dev.portfolio.api.modules.profile;

import dev.portfolio.api.common.exception.NotFoundException;
import dev.portfolio.api.modules.profile.dto.ProfileResponse;
import dev.portfolio.api.modules.profile.dto.UpsertProfileRequest;
import io.quarkus.cache.CacheInvalidateAll;
import io.quarkus.cache.CacheResult;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;

/**
 * Regras de negocio e cache do perfil profissional.
 */
@ApplicationScoped
public class ProfileService {

    @Inject
    ProfileRepository repository;

    @Inject
    ProfileSocialLinkRepository socialLinkRepository;

    @Inject
    ProfileMapper mapper;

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
        DeveloperProfile profile = repository.findCurrentWithStacks()
                .orElseGet(DeveloperProfile::createEmpty);

        List<ProfileSocialLink> newLinks = mapper.buildSocialLinks(profile, request);
        mapper.applyRequest(profile, request, newLinks);
        repository.persist(profile);

        socialLinkRepository.deleteByProfileId(profile.getId());
        for (ProfileSocialLink link : newLinks) {
            socialLinkRepository.persist(link);
        }

        return mapper.toResponse(profile, newLinks);
    }

    private ProfileResponse getProfile() {
        DeveloperProfile profile = repository.findCurrentWithStacks()
                .orElseThrow(() -> new NotFoundException("Developer profile has not been configured yet."));
        List<ProfileSocialLink> socialLinks = socialLinkRepository.findByProfileIdOrdered(profile.getId());
        return mapper.toResponse(profile, socialLinks);
    }
}
