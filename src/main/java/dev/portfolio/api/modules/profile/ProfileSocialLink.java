package dev.portfolio.api.modules.profile;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.UUID;

/**
 * Rede social vinculada ao perfil do desenvolvedor com handle e URL normalizados.
 */
@Entity
@Table(name = "profile_social_links")
public class ProfileSocialLink {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profile_id", nullable = false)
    private DeveloperProfile profile;

    @Enumerated(EnumType.STRING)
    @Column(name = "network", nullable = false, length = 40)
    private SocialNetwork network;

    @Column(name = "handle", nullable = false, length = 180)
    private String handle;

    @Column(name = "url", nullable = false, length = 300)
    private String url;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    protected ProfileSocialLink() {
        // Requerido pelo Hibernate ORM
    }

    public static ProfileSocialLink create(
            DeveloperProfile profile,
            SocialNetwork network,
            String rawHandle,
            int displayOrder
    ) {
        String normalizedHandle = network.normalizeHandle(rawHandle);
        ProfileSocialLink item = new ProfileSocialLink();
        item.id = UUID.randomUUID();
        item.profile = profile;
        item.network = network;
        item.handle = normalizedHandle;
        item.url = network.buildUrl(normalizedHandle);
        item.displayOrder = displayOrder;
        return item;
    }

    public UUID getId() { return id; }
    public DeveloperProfile getProfile() { return profile; }
    public SocialNetwork getNetwork() { return network; }
    public String getHandle() { return handle; }
    public String getUrl() { return url; }
    public int getDisplayOrder() { return displayOrder; }
}
