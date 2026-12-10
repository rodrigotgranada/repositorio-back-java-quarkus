package dev.portfolio.api.modules.project.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Item de imagem pertencente a galeria de um estudo de caso.
 */
public record ProjectMediaDto(
        @NotBlank(message = "Gallery image URL is required")
        @Size(max = 500)
        String imageUrl,

        @Size(max = 240)
        String caption,

        @Min(value = 0, message = "Display order must be zero or positive")
        int displayOrder
) {
}
