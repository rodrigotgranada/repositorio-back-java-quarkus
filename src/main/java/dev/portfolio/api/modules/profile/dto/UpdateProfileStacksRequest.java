package dev.portfolio.api.modules.profile.dto;

import jakarta.validation.Valid;

import java.util.List;

/**
 * Payload parcial para atualizacao da lista de tecnologias do perfil.
 */
public record UpdateProfileStacksRequest(
        List<@Valid ProfileStackItemDto> stacks
) {
}
