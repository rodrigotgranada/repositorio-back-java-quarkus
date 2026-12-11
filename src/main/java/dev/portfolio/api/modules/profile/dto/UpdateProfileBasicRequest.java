package dev.portfolio.api.modules.profile.dto;

import dev.portfolio.api.modules.profile.AvailabilityStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Payload parcial para atualizacao de dados basicos e apresentacao do perfil.
 */
public record UpdateProfileBasicRequest(
        @NotBlank(message = "Full name is required")
        @Size(max = 120)
        String fullName,

        @NotBlank(message = "Headline is required")
        @Size(max = 180)
        String headline,

        @NotBlank(message = "Pitch is required")
        String pitch,

        @NotBlank(message = "Bio is required")
        String bio,

        @Size(max = 120)
        String location,

        @NotNull(message = "Availability status is required")
        AvailabilityStatus availabilityStatus
) {
}
