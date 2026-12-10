package dev.portfolio.api.modules.experience;

import dev.portfolio.api.common.util.TextSanitizer;
import dev.portfolio.api.modules.experience.dto.ExperienceResponse;
import dev.portfolio.api.modules.experience.dto.UpsertExperienceRequest;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Mapper dedicado entre {@link Experience} e DTOs.
 */
@ApplicationScoped
public class ExperienceMapper {

    public ExperienceResponse toResponse(Experience entity) {
        return new ExperienceResponse(
                entity.getId(),
                entity.getTitle(),
                entity.getOrganization(),
                entity.getType(),
                entity.getLocation(),
                entity.getStartDate(),
                entity.getEndDate(),
                entity.isCurrent(),
                entity.getDescription(),
                entity.getHighlights(),
                entity.getDisplayOrder(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public void applyRequest(Experience entity, UpsertExperienceRequest request) {
        entity.update(
                request.title().trim(),
                request.organization().trim(),
                request.type(),
                TextSanitizer.trimToNull(request.location()),
                request.startDate(),
                request.endDate(),
                request.current(),
                request.description().trim(),
                TextSanitizer.trimToNull(request.highlights()),
                request.displayOrder()
        );
    }
}
