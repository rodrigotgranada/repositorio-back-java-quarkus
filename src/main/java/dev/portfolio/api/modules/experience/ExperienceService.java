package dev.portfolio.api.modules.experience;

import dev.portfolio.api.common.config.RuntimeSettingsProvider;
import dev.portfolio.api.common.exception.BusinessRuleException;
import dev.portfolio.api.common.exception.NotFoundException;
import dev.portfolio.api.common.util.DateTimeUtils;
import dev.portfolio.api.modules.experience.dto.ExperienceResponse;
import dev.portfolio.api.modules.experience.dto.UpsertExperienceRequest;
import io.quarkus.cache.CacheInvalidateAll;
import io.quarkus.cache.CacheResult;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Regras de negocio e cache da linha do tempo de experiencias.
 */
@ApplicationScoped
public class ExperienceService {

    @Inject
    ExperienceRepository repository;

    @Inject
    ExperienceMapper mapper;

    @Inject
    RuntimeSettingsProvider settingsProvider;

    @CacheResult(cacheName = "public-experiences")
    public List<ExperienceResponse> listPublic() {
        if (!settingsProvider.current().experiencesEnabled()) {
            throw new NotFoundException("Experiences module is currently disabled.");
        }
        return repository.findAllActiveOrdered().stream()
                .map(mapper::toResponse)
                .toList();
    }

    public List<ExperienceResponse> listAdmin() {
        return repository.findAllActiveOrdered().stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional
    @CacheInvalidateAll(cacheName = "public-experiences")
    public ExperienceResponse create(UpsertExperienceRequest request) {
        validateRequest(request);
        Experience entity = Experience.createNew();
        mapper.applyRequest(entity, request);
        repository.persist(entity);
        return mapper.toResponse(entity);
    }

    @Transactional
    @CacheInvalidateAll(cacheName = "public-experiences")
    public ExperienceResponse update(UUID id, UpsertExperienceRequest request) {
        validateRequest(request);
        Experience entity = repository.findActiveById(id)
                .orElseThrow(() -> new NotFoundException("Experience not found."));
        mapper.applyRequest(entity, request);
        return mapper.toResponse(entity);
    }

    @Transactional
    @CacheInvalidateAll(cacheName = "public-experiences")
    public void delete(UUID id) {
        Experience entity = repository.findActiveById(id)
                .orElseThrow(() -> new NotFoundException("Experience not found."));
        entity.markDeleted();
    }

    private void validateRequest(UpsertExperienceRequest request) {
        if (request.current() && request.endDate() != null) {
            throw new BusinessRuleException("Current experience must not have an end date.");
        }
        DateTimeUtils.requireValidRange(request.startDate(), request.endDate());
    }
}
