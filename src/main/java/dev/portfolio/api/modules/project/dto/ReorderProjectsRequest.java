package dev.portfolio.api.modules.project.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

/**
 * Payload para reordenacao por drag-and-drop dos projetos administrativos.
 */
public record ReorderProjectsRequest(
        @NotNull(message = "Ordered project IDs are required")
        @NotEmpty(message = "At least one project ID is required")
        List<UUID> orderedIds
) {
}
