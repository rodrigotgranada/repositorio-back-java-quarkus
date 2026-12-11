package dev.portfolio.api.modules.profile;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Entidade principal do perfil profissional e curriculo exibido no portfolio.
 */
@Entity
@Table(name = "developer_profile")
public class DeveloperProfile {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(name = "headline", nullable = false, length = 180)
    private String headline;

    @Column(name = "pitch", nullable = false, columnDefinition = "TEXT")
    private String pitch;

    @Column(name = "bio", nullable = false, columnDefinition = "TEXT")
    private String bio;

    @Column(name = "location", length = 120)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(name = "availability_status", nullable = false, length = 40)
    private AvailabilityStatus availabilityStatus;

    @Column(name = "contact_email", nullable = false, length = 160)
    private String contactEmail;

    @Column(name = "github_url", length = 255)
    private String githubUrl;

    @Column(name = "linkedin_url", length = 255)
    private String linkedinUrl;

    @Column(name = "whatsapp_url", length = 255)
    private String whatsappUrl;

    @Column(name = "instagram_url", length = 255)
    private String instagramUrl;

    @Column(name = "twitter_url", length = 255)
    private String twitterUrl;

    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    @Column(name = "resume_pdf_url", length = 500)
    private String resumePdfUrl;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("displayOrder ASC")
    private List<ProfileStackItem> stacks = new ArrayList<>();

    protected DeveloperProfile() {
        // Requerido pelo Hibernate ORM
    }

    public static DeveloperProfile createEmpty() {
        DeveloperProfile profile = new DeveloperProfile();
        profile.id = UUID.randomUUID();
        profile.fullName = "";
        profile.headline = "";
        profile.pitch = "";
        profile.bio = "";
        profile.availabilityStatus = AvailabilityStatus.OPEN_TO_WORK;
        profile.contactEmail = "";
        return profile;
    }

    public void updateBasicInfo(
            String fullName,
            String headline,
            String pitch,
            String bio,
            String location,
            AvailabilityStatus availabilityStatus
    ) {
        this.fullName = fullName;
        this.headline = headline;
        this.pitch = pitch;
        this.bio = bio;
        this.location = location;
        this.availabilityStatus = availabilityStatus;
    }

    public void updateChannels(
            String contactEmail,
            String githubUrl,
            String linkedinUrl,
            String whatsappUrl,
            String instagramUrl,
            String twitterUrl
    ) {
        this.contactEmail = contactEmail;
        this.githubUrl = githubUrl;
        this.linkedinUrl = linkedinUrl;
        this.whatsappUrl = whatsappUrl;
        this.instagramUrl = instagramUrl;
        this.twitterUrl = twitterUrl;
    }

    public void updateMedia(String avatarUrl, String resumePdfUrl) {
        this.avatarUrl = avatarUrl;
        this.resumePdfUrl = resumePdfUrl;
    }

    public void updateDetails(
            String fullName,
            String headline,
            String pitch,
            String bio,
            String location,
            AvailabilityStatus availabilityStatus,
            String contactEmail
    ) {
        this.fullName = fullName;
        this.headline = headline;
        this.pitch = pitch;
        this.bio = bio;
        this.location = location;
        this.availabilityStatus = availabilityStatus;
        this.contactEmail = contactEmail;
    }

    public void updateLinksAndMedia(
            String githubUrl,
            String linkedinUrl,
            String whatsappUrl,
            String instagramUrl,
            String twitterUrl,
            String avatarUrl,
            String resumePdfUrl
    ) {
        this.githubUrl = githubUrl;
        this.linkedinUrl = linkedinUrl;
        this.whatsappUrl = whatsappUrl;
        this.instagramUrl = instagramUrl;
        this.twitterUrl = twitterUrl;
        this.avatarUrl = avatarUrl;
        this.resumePdfUrl = resumePdfUrl;
    }

    public void replaceStacks(List<ProfileStackItem> newStacks) {
        this.stacks.clear();
        if (newStacks != null) {
            this.stacks.addAll(newStacks);
        }
    }

    @PrePersist
    @PreUpdate
    void touchTimestamp() {
        if (this.id == null) {
            this.id = UUID.randomUUID();
        }
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getFullName() { return fullName; }
    public String getHeadline() { return headline; }
    public String getPitch() { return pitch; }
    public String getBio() { return bio; }
    public String getLocation() { return location; }
    public AvailabilityStatus getAvailabilityStatus() { return availabilityStatus; }
    public String getContactEmail() { return contactEmail; }
    public String getGithubUrl() { return githubUrl; }
    public String getLinkedinUrl() { return linkedinUrl; }
    public String getWhatsappUrl() { return whatsappUrl; }
    public String getInstagramUrl() { return instagramUrl; }
    public String getTwitterUrl() { return twitterUrl; }
    public String getAvatarUrl() { return avatarUrl; }
    public String getResumePdfUrl() { return resumePdfUrl; }
    public Instant getUpdatedAt() { return updatedAt; }
    public List<ProfileStackItem> getStacks() { return stacks; }
}
