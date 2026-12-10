package dev.portfolio.api.modules.experience.dto;

import dev.portfolio.api.modules.experience.ExperienceType;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO de leitura de experiencia profissional ou academica.
 */
public record ExperienceResponse(
        UUID id,
        String title,
        String organization,
        ExperienceType type,
        String location,
        Instant startDate,
        Instant endDate,
        boolean current,
        String description,
        String highlights,
        int displayOrder,
        Instant createdAt,
        Instant updatedAt
) {
}
