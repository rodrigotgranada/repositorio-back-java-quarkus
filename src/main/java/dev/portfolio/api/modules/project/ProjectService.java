package dev.portfolio.api.modules.project;

import dev.portfolio.api.common.config.RuntimeSettingsProvider;
import dev.portfolio.api.common.exception.BusinessRuleException;
import dev.portfolio.api.common.exception.NotFoundException;
import dev.portfolio.api.common.util.SlugUtils;
import dev.portfolio.api.common.util.TextSanitizer;
import dev.portfolio.api.modules.project.dto.ProjectDetailResponse;
import dev.portfolio.api.modules.project.dto.ProjectSummaryResponse;
import dev.portfolio.api.modules.project.dto.ReorderProjectsRequest;
import dev.portfolio.api.modules.project.dto.UpsertProjectRequest;
import io.quarkus.cache.CacheInvalidateAll;
import io.quarkus.cache.CacheResult;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Regras de negocio, cache e prevencao de N+1 para projetos e estudos de caso.
 */
@ApplicationScoped
public class ProjectService {

    @Inject
    ProjectRepository projectRepository;

    @Inject
    ProjectTagRepository tagRepository;

    @Inject
    ProjectMediaRepository mediaRepository;

    @Inject
    ProjectMapper mapper;

    @Inject
    RuntimeSettingsProvider settingsProvider;

    @CacheResult(cacheName = "public-projects")
    public List<ProjectSummaryResponse> listPublic(String tagFilter) {
        if (!settingsProvider.current().projectsEnabled()) {
            throw new NotFoundException("Projects module is currently disabled.");
        }
        List<Project> projects = projectRepository.findPublishedOrdered();
        List<ProjectSummaryResponse> summaries = mapSummariesWithoutNPlusOne(projects);

        String cleanFilter = TextSanitizer.trimToNull(tagFilter);
        if (cleanFilter == null) {
            return summaries;
        }
        String lowerFilter = cleanFilter.toLowerCase(Locale.ROOT);
        return summaries.stream()
                .filter(p -> p.tags().stream().anyMatch(t -> t.toLowerCase(Locale.ROOT).equals(lowerFilter)))
                .toList();
    }

    @CacheResult(cacheName = "public-case-study")
    public ProjectDetailResponse getPublicBySlug(String slug) {
        if (!settingsProvider.current().projectsEnabled()) {
            throw new NotFoundException("Projects module is currently disabled.");
        }
        Project project = projectRepository.findPublishedBySlug(slug)
                .orElseThrow(() -> new NotFoundException("Project case study not found."));
        return loadDetail(project);
    }

    public List<ProjectSummaryResponse> listAdmin() {
        return mapSummariesWithoutNPlusOne(projectRepository.findAllActiveOrdered());
    }

    public ProjectDetailResponse getAdminById(UUID id) {
        Project project = projectRepository.findActiveById(id)
                .orElseThrow(() -> new NotFoundException("Project not found."));
        return loadDetail(project);
    }

    @Transactional
    @CacheInvalidateAll(cacheName = "public-projects")
    @CacheInvalidateAll(cacheName = "public-case-study")
    public ProjectDetailResponse create(UpsertProjectRequest request) {
        String slug = resolveAndValidateSlug(request, null);
        Project project = Project.createNew();
        mapper.applyRequest(project, request, slug);
        projectRepository.persist(project);
        resequenceWithTarget(project, request.displayOrder());
        return mapper.toDetail(project, project.getTags(), project.getGallery());
    }

    @Transactional
    @CacheInvalidateAll(cacheName = "public-projects")
    @CacheInvalidateAll(cacheName = "public-case-study")
    public ProjectDetailResponse update(UUID id, UpsertProjectRequest request) {
        Project project = projectRepository.findActiveById(id)
                .orElseThrow(() -> new NotFoundException("Project not found."));

        String slug = resolveAndValidateSlug(request, id);
        mapper.applyRequest(project, request, slug);
        resequenceWithTarget(project, request.displayOrder());
        return mapper.toDetail(project, project.getTags(), project.getGallery());
    }

    @Transactional
    @CacheInvalidateAll(cacheName = "public-projects")
    @CacheInvalidateAll(cacheName = "public-case-study")
    public List<ProjectSummaryResponse> reorder(ReorderProjectsRequest request) {
        List<Project> active = projectRepository.findAllActiveOrdered();
        Map<UUID, Project> byId = new LinkedHashMap<>();
        for (Project item : active) {
            byId.put(item.getId(), item);
        }

        List<Project> reordered = new ArrayList<>();
        for (UUID id : request.orderedIds()) {
            Project matched = byId.remove(id);
            if (matched != null) {
                reordered.add(matched);
            }
        }
        reordered.addAll(byId.values());
        assignContiguousOrders(reordered);
        return mapSummariesWithoutNPlusOne(reordered);
    }

    @Transactional
    @CacheInvalidateAll(cacheName = "public-projects")
    @CacheInvalidateAll(cacheName = "public-case-study")
    public void delete(UUID id) {
        Project project = projectRepository.findActiveById(id)
                .orElseThrow(() -> new NotFoundException("Project not found."));
        project.markDeleted();
        List<Project> remaining = projectRepository.findAllActiveOrdered().stream()
                .filter(p -> !p.getId().equals(id))
                .toList();
        assignContiguousOrders(remaining);
    }

    private void resequenceWithTarget(Project targetProject, int desiredOrder) {
        List<Project> others = projectRepository.findAllActiveOrdered().stream()
                .filter(p -> !p.getId().equals(targetProject.getId()))
                .toList();

        List<Project> ordered = new ArrayList<>(others);
        int clampedIndex = Math.max(0, Math.min(desiredOrder, ordered.size()));
        ordered.add(clampedIndex, targetProject);
        assignContiguousOrders(ordered);
    }

    private void assignContiguousOrders(List<Project> ordered) {
        for (int idx = 0; idx < ordered.size(); idx++) {
            ordered.get(idx).updateDisplayOrder(idx);
        }
    }

    private String resolveAndValidateSlug(UpsertProjectRequest request, UUID currentId) {
        String rawSource = TextSanitizer.trimToNull(request.slug());
        String slug = SlugUtils.toSlug(rawSource != null ? rawSource : request.title());

        if (projectRepository.existsActiveSlugExcludingId(slug, currentId)) {
            throw new BusinessRuleException("A project with slug '" + slug + "' already exists.");
        }
        return slug;
    }

    private List<ProjectSummaryResponse> mapSummariesWithoutNPlusOne(List<Project> projects) {
        if (projects.isEmpty()) {
            return List.of();
        }
        List<UUID> ids = projects.stream().map(Project::getId).toList();
        Map<UUID, List<ProjectTag>> tagsByProject = tagRepository.findGroupedByProjectIds(ids);

        return projects.stream()
                .map(p -> mapper.toSummary(p, tagsByProject.getOrDefault(p.getId(), List.of())))
                .toList();
    }

    private ProjectDetailResponse loadDetail(Project project) {
        List<UUID> ids = List.of(project.getId());
        List<ProjectTag> tags = tagRepository.findGroupedByProjectIds(ids)
                .getOrDefault(project.getId(), List.of());
        List<ProjectMedia> gallery = mediaRepository.findGroupedByProjectIds(ids)
                .getOrDefault(project.getId(), List.of());
        return mapper.toDetail(project, tags, gallery);
    }
}
