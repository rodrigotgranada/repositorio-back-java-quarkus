package dev.portfolio.api.modules.project.dto;

import dev.portfolio.api.modules.project.ProjectStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Payload de criacao ou edicao de projeto/estudo de caso.
 */
public record UpsertProjectRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 160)
        String title,

        @Size(max = 180)
        String slug,

        @NotBlank(message = "Summary is required")
        @Size(max = 500)
        String summary,

        @NotBlank(message = "Problem statement is required")
        String problemStatement,

        @NotBlank(message = "Architecture decisions are required")
        String architectureDecisions,

        @NotBlank(message = "Trade-offs are required")
        String tradeOffs,

        @NotNull(message = "Status is required")
        ProjectStatus status,

        boolean featured,

        boolean published,

        @Size(max = 500)
        String coverImageUrl,

        @Size(max = 500)
        String liveUrl,

        @Size(max = 500)
        String repositoryUrl,

        boolean repositoryPrivate,

        @Size(max = 300)
        String repositoryNote,

        @Min(value = 0, message = "Display order must be zero or positive")
        int displayOrder,

        List<@NotBlank(message = "Tag cannot be blank") @Size(max = 60) String> tags,

        @Valid
        List<ProjectMediaDto> gallery
) {
}
