package dev.portfolio.api.modules.project.dto;

import dev.portfolio.api.modules.project.ProjectStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Visao completa de estudo de caso arquitetural com galeria e trade-offs.
 */
public record ProjectDetailResponse(
        UUID id,
        String title,
        String slug,
        String summary,
        String problemStatement,
        String architectureDecisions,
        String tradeOffs,
        ProjectStatus status,
        boolean featured,
        boolean published,
        String coverImageUrl,
        String liveUrl,
        String repositoryUrl,
        boolean repositoryPrivate,
        String repositoryNote,
        int displayOrder,
        List<String> tags,
        List<ProjectMediaDto> gallery,
        Instant createdAt,
        Instant updatedAt
) {
}
