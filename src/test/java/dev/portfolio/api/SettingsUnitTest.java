package dev.portfolio.api;

import dev.portfolio.api.modules.settings.AppSettings;
import dev.portfolio.api.modules.settings.AppSettingsMapper;
import dev.portfolio.api.modules.settings.dto.UpdateAppSettingsRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SettingsUnitTest {

    @Test
    void appSettingsMapperShouldMapAndNormalizeFields() {
        AppSettingsMapper mapper = new AppSettingsMapper();
        AppSettings entity = AppSettings.createDefault(
                false,
                "Portfolio <noreply@dev.com>",
                "owner@dev.com",
                "local",
                null,
                "portfolio",
                "/public/media"
        );

        mapper.applyRequest(entity, new UpdateAppSettingsRequest(
                true,
                "  Portfolio <hello@dev.com>  ",
                "  ADMIN@DEV.COM  ",
                "firebase",
                "  my-bucket.appspot.com  ",
                "  assets  ",
                " /public/media ",
                false,
                true,
                false,
                true,
                false
        ));

        var response = mapper.toResponse(entity);
        assertTrue(response.emailEnabled());
        assertEquals("Portfolio <hello@dev.com>", response.emailFrom());
        assertEquals("admin@dev.com", response.emailTo());
        assertEquals("firebase", response.storageProvider());
        assertEquals("my-bucket.appspot.com", response.firebaseBucket());
        assertEquals("assets", response.firebaseFolder());
        assertFalse(response.projectsEnabled());
        assertTrue(response.aboutEnabled());
        assertFalse(response.experiencesEnabled());
        assertTrue(response.contactEnabled());
        assertFalse(response.adminLinkEnabled());

        var publicConfig = mapper.toPublicConfig(response);
        assertFalse(publicConfig.projectsEnabled());
        assertTrue(publicConfig.aboutEnabled());
        assertFalse(publicConfig.adminLinkEnabled());

        var runtime = mapper.toRuntime(response);
        assertFalse(runtime.firebaseBucket().isBlank());
        assertEquals("firebase", runtime.storageProvider());
        assertFalse(runtime.projectsEnabled());
    }
}
