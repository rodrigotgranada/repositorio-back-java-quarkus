package dev.portfolio.api.modules.profile;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.UUID;

/**
 * Repositorio Panache para links de redes sociais do perfil ordenados.
 */
@ApplicationScoped
public class ProfileSocialLinkRepository implements PanacheRepositoryBase<ProfileSocialLink, UUID> {

    public List<ProfileSocialLink> findByProfileIdOrdered(UUID profileId) {
        return find("profile.id = ?1 ORDER BY displayOrder ASC", profileId).list();
    }

    public void deleteByProfileId(UUID profileId) {
        delete("profile.id", profileId);
    }
}
