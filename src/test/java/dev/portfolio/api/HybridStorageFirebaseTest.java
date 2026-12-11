package dev.portfolio.api;

import dev.portfolio.api.common.config.RuntimeSettings;
import dev.portfolio.api.common.config.RuntimeSettingsProvider;
import dev.portfolio.api.common.storage.FirebaseAccessTokenProvider;
import dev.portfolio.api.common.storage.FirebaseStorageRestClient;
import dev.portfolio.api.common.storage.HybridStorageService;
import dev.portfolio.api.common.storage.MediaUploadCommand;
import dev.portfolio.api.common.storage.StoredMedia;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class HybridStorageFirebaseTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldUploadViaGcsMultipartRelatedAndBuildFirebaseDownloadUrl() throws Exception {
        Path pngFile = tempDir.resolve("sample.png");
        byte[] bytes = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47};
        Files.write(pngFile, bytes);

        FirebaseAccessTokenProvider tokenProvider = mock(FirebaseAccessTokenProvider.class);
        when(tokenProvider.getAccessToken()).thenReturn("ya29.mock-token");

        RuntimeSettingsProvider settingsProvider = () -> new RuntimeSettings(
                true,
                "Portfolio <onboarding@resend.dev>",
                "owner@test.dev",
                "firebase",
                "rodrigo-granada.appspot.com",
                "portfolio",
                "/public/media",
                true,
                true,
                true,
                true,
                true
        );

        FirebaseStorageRestClient restClient = mock(FirebaseStorageRestClient.class);
        when(restClient.uploadMultipart(any(), any(), any(), any(), any()))
                .thenReturn(new FirebaseStorageRestClient.GcsUploadResponse(
                        "portfolio/abc.png",
                        "rodrigo-granada.appspot.com"
                ));

        HybridStorageService storage = new HybridStorageService();
        setField(storage, "tokenProvider", tokenProvider);
        setField(storage, "settingsProvider", settingsProvider);
        setField(storage, "firebaseClient", restClient);
        setField(storage, "localDir", tempDir.toString());

        MediaUploadCommand cmd = new MediaUploadCommand(pngFile, "abc.png", "image/png", bytes.length);
        StoredMedia result = storage.store(cmd);

        ArgumentCaptor<byte[]> bodyCaptor = ArgumentCaptor.forClass(byte[].class);
        verify(restClient).uploadMultipart(
                eq("rodrigo-granada.appspot.com"),
                eq("multipart"),
                eq("Bearer ya29.mock-token"),
                org.mockito.ArgumentMatchers.startsWith("multipart/related; boundary=portfolio-"),
                bodyCaptor.capture()
        );

        String bodyText = new String(bodyCaptor.getValue(), StandardCharsets.UTF_8);
        assertTrue(bodyText.contains("firebaseStorageDownloadTokens"));
        assertTrue(bodyText.contains("portfolio/abc.png"));
        assertEquals("abc.png", result.fileName());
        assertTrue(result.url().startsWith(
                "https://firebasestorage.googleapis.com/v0/b/rodrigo-granada.appspot.com/o/portfolio%2Fabc.png?alt=media&token="
        ));
    }

    private void setField(Object target, String name, Object value) throws ReflectiveOperationException {
        var field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }
}
