package dev.portfolio.api.modules.profile.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Item de stack tecnologica associado ao perfil.
 */
public record ProfileStackItemDto(
        @NotBlank(message = "Stack category is required")
        @Size(max = 80, message = "Stack category must not exceed 80 characters")
        String category,

        @NotBlank(message = "Stack name is required")
        @Size(max = 80, message = "Stack name must not exceed 80 characters")
        String name,

        @Min(value = 0, message = "Display order must be zero or positive")
        int displayOrder
) {
}
