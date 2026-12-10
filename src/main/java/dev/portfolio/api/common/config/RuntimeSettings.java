package dev.portfolio.api.common.config;

/**
 * Configuracoes operacionais carregadas do banco de dados em tempo de execucao.
 */
public record RuntimeSettings(
        boolean emailEnabled,
        String emailFrom,
        String emailTo,
        String storageProvider,
        String firebaseBucket,
        String firebaseFolder,
        String storagePublicBaseUrl
) {
}
