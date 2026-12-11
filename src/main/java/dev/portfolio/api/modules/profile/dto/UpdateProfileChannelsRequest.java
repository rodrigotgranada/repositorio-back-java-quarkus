package dev.portfolio.api.modules.profile.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Payload parcial para atualizacao de e-mail publico e redes sociais do perfil.
 */
public record UpdateProfileChannelsRequest(
        @NotBlank(message = "Contact email is required")
        @Email(message = "Contact email must be valid")
        @Size(max = 160)
        String contactEmail,

        List<@Valid ProfileSocialLinkDto> socialLinks
) {
}
