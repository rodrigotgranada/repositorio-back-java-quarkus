package dev.portfolio.api.modules.profile.dto;

import dev.portfolio.api.modules.profile.SocialNetwork;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Item de rede social com seletor de rede, handle digitado e URL montada.
 */
public record ProfileSocialLinkDto(
        @NotNull(message = "Social network is required")
        SocialNetwork network,

        String label,

        @NotBlank(message = "Social handle is required")
        @Size(max = 180)
        String handle,

        String url,

        @Min(value = 0)
        int displayOrder
) {
}
