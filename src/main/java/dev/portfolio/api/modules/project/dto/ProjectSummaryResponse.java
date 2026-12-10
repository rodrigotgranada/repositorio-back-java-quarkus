package dev.portfolio.api.modules.project.dto;

import dev.portfolio.api.modules.project.ProjectStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Visao resumida de projeto para listagens e cards.
 */
public record ProjectSummaryResponse(
        UUID id,
        String title,
        String slug,
        String summary,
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
        Instant updatedAt
) {
}
