package dev.portfolio.api.modules.auth;

import io.quarkus.cache.CacheResult;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.security.PublicKey;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.HashMap;
import java.util.Map;

/**
 * Carrega e armazena em cache as chaves publicas RSA do Google/Firebase.
 */
@ApplicationScoped
public class GooglePublicKeyProvider {

    @Inject
    @RestClient
    GoogleCertsRestClient restClient;

    @CacheResult(cacheName = "google-x509-certs")
    public Map<String, PublicKey> loadPublicKeys() {
        Map<String, String> pemCertificates = restClient.fetchPublicCertificates();
        Map<String, PublicKey> keys = new HashMap<>();
        if (pemCertificates == null) {
            return keys;
        }
        pemCertificates.forEach((kid, pem) -> {
            if (kid != null && pem != null) {
                keys.put(kid, parsePublicKey(pem));
            }
        });
        return Map.copyOf(keys);
    }

    private PublicKey parsePublicKey(String pem) {
        try {
            CertificateFactory factory = CertificateFactory.getInstance("X.509");
            ByteArrayInputStream stream = new ByteArrayInputStream(pem.getBytes(StandardCharsets.UTF_8));
            X509Certificate certificate = (X509Certificate) factory.generateCertificate(stream);
            return certificate.getPublicKey();
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to parse Google X.509 certificate.", ex);
        }
    }
}
