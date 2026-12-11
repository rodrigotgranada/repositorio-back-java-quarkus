package dev.portfolio.api.modules.auth;

import dev.portfolio.api.common.security.PasswordHasher;
import dev.portfolio.api.modules.auth.dto.AdminProfileDto;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.UUID;

/**
 * Provisiona ou recupera a conta administrativa autorizada via Google Sign-In.
 */
@ApplicationScoped
public class AdminAccountProvisioner {

    private static final String ADMIN_ROLE = "ADMIN";

    @Inject
    AdminUserRepository repository;

    @Inject
    PasswordHasher passwordHasher;

    @Transactional
    public AdminProfileDto findOrCreateGoogleAdmin(String email, String displayName) {
        AdminUser user = repository.findByEmail(email)
                .orElseGet(() -> createGoogleBackedAdmin(email, displayName));
        return new AdminProfileDto(user.getId(), user.getEmail(), user.getName(), user.getRole());
    }

    private AdminUser createGoogleBackedAdmin(String email, String displayName) {
        String safeName = displayName == null || displayName.isBlank() ? email : displayName.trim();
        String randomSecret = UUID.randomUUID() + "-" + UUID.randomUUID();
        AdminUser created = AdminUser.create(email, safeName, passwordHasher.hash(randomSecret), ADMIN_ROLE);
        repository.persist(created);
        return created;
    }
}
