package dev.portfolio.api.common.security;

import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Servico de hash e verificacao de senhas utilizando BCrypt (Elytron).
 */
@ApplicationScoped
public class PasswordHasher {

    private static final int BCRYPT_COST = 12;

    public String hash(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Password must not be blank");
        }
        return BcryptUtil.bcryptHash(rawPassword, BCRYPT_COST);
    }

    public boolean verify(String rawPassword, String passwordHash) {
        if (rawPassword == null || passwordHash == null || passwordHash.isBlank()) {
            return false;
        }
        return BcryptUtil.matches(rawPassword, passwordHash);
    }
}
