package dev.portfolio.api.common.config;

/**
 * Configuracoes operacionais e flags de modulos carregadas do banco em tempo de execucao.
 */
public record RuntimeSettings(
        boolean emailEnabled,
        String emailFrom,
        String emailTo,
        String storageProvider,
        String firebaseBucket,
        String firebaseFolder,
        String storagePublicBaseUrl,
        boolean projectsEnabled,
        boolean aboutEnabled,
        boolean experiencesEnabled,
        boolean contactEnabled,
        boolean adminLinkEnabled
) {
}
