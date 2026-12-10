package dev.portfolio.api.modules.profile;

import dev.portfolio.api.common.exception.NotFoundException;
import dev.portfolio.api.modules.profile.dto.ProfileResponse;
import dev.portfolio.api.modules.profile.dto.UpsertProfileRequest;
import io.quarkus.cache.CacheInvalidateAll;
import io.quarkus.cache.CacheResult;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

/**
 * Regras de negocio e cache do perfil profissional.
 */
@ApplicationScoped
public class ProfileService {

    @Inject
    ProfileRepository repository;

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

        mapper.applyRequest(profile, request);
        repository.persist(profile);
        return mapper.toResponse(profile);
    }

    private ProfileResponse getProfile() {
        DeveloperProfile profile = repository.findCurrentWithStacks()
                .orElseThrow(() -> new NotFoundException("Developer profile has not been configured yet."));
        return mapper.toResponse(profile);
    }
}
