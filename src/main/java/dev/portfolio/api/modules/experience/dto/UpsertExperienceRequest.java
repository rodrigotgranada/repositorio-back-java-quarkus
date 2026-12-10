package dev.portfolio.api.modules.experience.dto;

import dev.portfolio.api.modules.experience.ExperienceType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

/**
 * Payload de criacao ou edicao de experiencia.
 */
public record UpsertExperienceRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 140)
        String title,

        @NotBlank(message = "Organization is required")
        @Size(max = 140)
        String organization,

        @NotNull(message = "Experience type is required")
        ExperienceType type,

        @Size(max = 120)
        String location,

        @NotNull(message = "Start date is required")
        Instant startDate,

        Instant endDate,

        boolean current,

        @NotBlank(message = "Description is required")
        String description,

        String highlights,

        @Min(value = 0, message = "Display order must be zero or positive")
        int displayOrder
) {
}
