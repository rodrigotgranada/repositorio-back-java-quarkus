package dev.portfolio.api.modules.project;

import dev.portfolio.api.common.util.TextSanitizer;
import dev.portfolio.api.modules.project.dto.ProjectDetailResponse;
import dev.portfolio.api.modules.project.dto.ProjectMediaDto;
import dev.portfolio.api.modules.project.dto.ProjectSummaryResponse;
import dev.portfolio.api.modules.project.dto.UpsertProjectRequest;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.ArrayList;
import java.util.List;

/**
 * Mapper dedicado entre {@link Project} e DTOs de listagem/detalhe.
 */
@ApplicationScoped
public class ProjectMapper {

    public ProjectSummaryResponse toSummary(Project entity, List<ProjectTag> tags) {
        List<String> tagNames = tags.stream()
                .map(ProjectTag::getName)
                .toList();

        return new ProjectSummaryResponse(
                entity.getId(),
                entity.getTitle(),
                entity.getSlug(),
                entity.getSummary(),
                entity.getStatus(),
                entity.isFeatured(),
                entity.isPublished(),
                entity.getCoverImageUrl(),
                entity.getLiveUrl(),
                entity.getRepositoryUrl(),
                entity.isRepositoryPrivate(),
                entity.getRepositoryNote(),
                entity.getDisplayOrder(),
                tagNames,
                entity.getUpdatedAt()
        );
    }

    public ProjectDetailResponse toDetail(Project entity, List<ProjectTag> tags, List<ProjectMedia> gallery) {
        List<String> tagNames = tags.stream().map(ProjectTag::getName).toList();
        List<ProjectMediaDto> mediaDtos = gallery.stream()
                .map(m -> new ProjectMediaDto(m.getImageUrl(), m.getCaption(), m.getDisplayOrder()))
                .toList();

        return new ProjectDetailResponse(
                entity.getId(),
                entity.getTitle(),
                entity.getSlug(),
                entity.getSummary(),
                entity.getProblemStatement(),
                entity.getArchitectureDecisions(),
                entity.getTradeOffs(),
                entity.getStatus(),
                entity.isFeatured(),
                entity.isPublished(),
                entity.getCoverImageUrl(),
                entity.getLiveUrl(),
                entity.getRepositoryUrl(),
                entity.isRepositoryPrivate(),
                entity.getRepositoryNote(),
                entity.getDisplayOrder(),
                tagNames,
                mediaDtos,
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public void applyRequest(Project entity, UpsertProjectRequest request, String resolvedSlug) {
        entity.updateContent(
                request.title().trim(),
                resolvedSlug,
                request.summary().trim(),
                request.problemStatement().trim(),
                request.architectureDecisions().trim(),
                request.tradeOffs().trim(),
                request.status(),
                request.featured(),
                request.published(),
                request.displayOrder()
        );

        entity.updateLinksAndMedia(
                TextSanitizer.sanitizeMediaUrl(request.coverImageUrl(), "coverImageUrl"),
                TextSanitizer.trimToNull(request.liveUrl()),
                TextSanitizer.trimToNull(request.repositoryUrl()),
                request.repositoryPrivate(),
                TextSanitizer.trimToNull(request.repositoryNote())
        );

        entity.replaceTags(buildTags(entity, request.tags()));
        entity.replaceGallery(buildGallery(entity, request.gallery()));
    }

    private List<ProjectTag> buildTags(Project entity, List<String> rawTags) {
        if (rawTags == null || rawTags.isEmpty()) {
            return List.of();
        }
        List<ProjectTag> result = new ArrayList<>(rawTags.size());
        for (int i = 0; i < rawTags.size(); i++) {
            String clean = TextSanitizer.trimToNull(rawTags.get(i));
            if (clean != null) {
                result.add(ProjectTag.create(entity, clean, i));
            }
        }
        return result;
    }

    private List<ProjectMedia> buildGallery(Project entity, List<ProjectMediaDto> rawGallery) {
        if (rawGallery == null || rawGallery.isEmpty()) {
            return List.of();
        }
        List<ProjectMedia> result = new ArrayList<>(rawGallery.size());
        for (ProjectMediaDto dto : rawGallery) {
            String safeUrl = TextSanitizer.sanitizeMediaUrl(dto.imageUrl(), "gallery.imageUrl");
            result.add(ProjectMedia.create(
                    entity,
                    safeUrl,
                    TextSanitizer.trimToNull(dto.caption()),
                    dto.displayOrder()
            ));
        }
        return result;
    }
}
