package dev.portfolio.api;

import dev.portfolio.api.common.email.EmailDeliveryStatus;
import dev.portfolio.api.common.exception.BusinessRuleException;
import dev.portfolio.api.modules.contact.ContactMapper;
import dev.portfolio.api.modules.contact.ContactMessage;
import dev.portfolio.api.modules.contact.dto.SubmitContactRequest;
import dev.portfolio.api.modules.experience.Experience;
import dev.portfolio.api.modules.experience.ExperienceMapper;
import dev.portfolio.api.modules.experience.ExperienceType;
import dev.portfolio.api.modules.experience.dto.UpsertExperienceRequest;
import dev.portfolio.api.modules.profile.AvailabilityStatus;
import dev.portfolio.api.modules.profile.DeveloperProfile;
import dev.portfolio.api.modules.profile.ProfileMapper;
import dev.portfolio.api.modules.profile.SocialNetwork;
import dev.portfolio.api.modules.profile.dto.ProfileSocialLinkDto;
import dev.portfolio.api.modules.profile.dto.ProfileStackItemDto;
import dev.portfolio.api.modules.profile.dto.UpdateProfileBasicRequest;
import dev.portfolio.api.modules.profile.dto.UpdateProfileChannelsRequest;
import dev.portfolio.api.modules.profile.dto.UpdateProfileMediaRequest;
import dev.portfolio.api.modules.profile.dto.UpdateProfileStacksRequest;
import dev.portfolio.api.modules.profile.dto.UpsertProfileRequest;
import dev.portfolio.api.modules.project.Project;
import dev.portfolio.api.modules.project.ProjectMapper;
import dev.portfolio.api.modules.project.ProjectStatus;
import dev.portfolio.api.modules.project.dto.ProjectMediaDto;
import dev.portfolio.api.modules.project.dto.UpsertProjectRequest;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MappersUnitTest {

    @Test
    void profileMapperShouldMapAndRejectBlobUrls() {
        ProfileMapper mapper = new ProfileMapper();
        DeveloperProfile entity = DeveloperProfile.createEmpty();
        UpsertProfileRequest request = new UpsertProfileRequest(
                "Rafael", "Java Engineer", "Pitch", "Bio", "Pelotas, RS",
                AvailabilityStatus.OPEN_TO_WORK, "RAFAEL@DEV.COM",
                null, null, null, null, null,
                "/public/media/avatar.png", "/public/media/cv.pdf",
                List.of(new ProfileStackItemDto("Backend", "Quarkus", 0)),
                List.of(
                        new ProfileSocialLinkDto(SocialNetwork.GITHUB, null, "rafael", null, 0),
                        new ProfileSocialLinkDto(SocialNetwork.INSTAGRAM, null, "@rafael.dev", null, 1),
                        new ProfileSocialLinkDto(SocialNetwork.WHATSAPP, null, "+55 (53) 99999-9999", null, 2)
                )
        );

        var links = mapper.buildSocialLinks(entity, request);
        mapper.applyRequest(entity, request, links);
        var response = mapper.toResponse(entity, links);
        assertEquals("rafael@dev.com", response.contactEmail());
        assertEquals("https://github.com/rafael", response.githubUrl());
        assertEquals("https://instagram.com/rafael.dev", response.instagramUrl());
        assertEquals("https://wa.me/5553999999999", response.whatsappUrl());
        assertEquals(3, response.socialLinks().size());
        assertEquals(1, response.stacks().size());

        UpsertProfileRequest badRequest = new UpsertProfileRequest(
                "Rafael", "Java", "Pitch", "Bio", null,
                AvailabilityStatus.OPEN_TO_WORK, "rafael@dev.com",
                null, null, null, null, null, "blob:http://localhost/123", null, List.of(), List.of()
        );
        assertThrows(BusinessRuleException.class, () -> mapper.applyRequest(entity, badRequest, List.of()));

        mapper.applyBasic(entity, new UpdateProfileBasicRequest(
                "Rodrigo", "Tech Lead", "Novo pitch", "Nova bio", "RS", AvailabilityStatus.FREELANCE
        ));
        var partialLinks = mapper.buildSocialLinks(entity, List.of(
                new ProfileSocialLinkDto(SocialNetwork.LINKEDIN, null, "rodrigo", null, 0)
        ));
        mapper.applyChannels(entity, new UpdateProfileChannelsRequest("CONTATO@DEV.COM", List.of()), partialLinks);
        mapper.applyMedia(entity, new UpdateProfileMediaRequest("/public/media/a.png", "/public/media/c.pdf"));
        mapper.applyStacks(entity, new UpdateProfileStacksRequest(List.of()));

        var partialResponse = mapper.toResponse(entity, partialLinks);
        assertEquals("Rodrigo", partialResponse.fullName());
        assertEquals("contato@dev.com", partialResponse.contactEmail());
        assertEquals("https://linkedin.com/in/rodrigo", partialResponse.linkedinUrl());
        assertEquals("/public/media/a.png", partialResponse.avatarUrl());
        assertEquals(0, partialResponse.stacks().size());
    }

    @Test
    void experienceMapperShouldClearEndDateWhenCurrent() {
        ExperienceMapper mapper = new ExperienceMapper();
        Experience entity = Experience.createNew();
        mapper.applyRequest(entity, new UpsertExperienceRequest(
                "Engenheiro", "Empresa", ExperienceType.WORK, "Remoto",
                Instant.parse("2024-01-01T00:00:00Z"),
                Instant.parse("2025-01-01T00:00:00Z"),
                true, "Descricao", null, 1
        ));
        var response = mapper.toResponse(entity);
        assertTrue(response.current());
        assertNull(response.endDate());
    }

    @Test
    void projectMapperShouldHideRepoUrlWhenPrivate() {
        ProjectMapper mapper = new ProjectMapper();
        Project entity = Project.createNew();
        mapper.applyRequest(entity, new UpsertProjectRequest(
                "Portal EC Pelotas", "portal-ec-pelotas", "Resumo", "Problema",
                "Arquitetura", "Trade-offs", ProjectStatus.IN_PRODUCTION,
                true, true, "/public/media/cover.png", "https://ecpelotas.com.br",
                "https://github.com/private/repo", true, "Repositorio institucional privado",
                0, List.of("Java", "Quarkus"),
                List.of(new ProjectMediaDto("/public/media/shot1.png", "Home", 0))
        ), "portal-ec-pelotas");

        var detail = mapper.toDetail(entity, entity.getTags(), entity.getGallery());
        assertTrue(detail.repositoryPrivate());
        assertNull(detail.repositoryUrl());
        assertEquals(2, detail.tags().size());
        assertEquals(1, detail.gallery().size());
    }

    @Test
    void contactMapperShouldNormalizeEmailAndMapPendingStatus() {
        ContactMapper mapper = new ContactMapper();
        ContactMessage entity = mapper.toPendingEntity(new SubmitContactRequest(
                "  Maria  ", "  MARIA@EXAMPLE.COM ", " Projeto ", " Ola ", ""
        ));
        assertEquals("maria@example.com", entity.getSenderEmail());
        assertEquals(EmailDeliveryStatus.PENDING, entity.getEmailNotificationStatus());
    }
}
