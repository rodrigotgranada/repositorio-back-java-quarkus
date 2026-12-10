package dev.portfolio.api;

import dev.portfolio.api.common.exception.BusinessRuleException;
import dev.portfolio.api.common.storage.MediaUploadCommand;
import dev.portfolio.api.common.storage.UploadValidationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UploadValidationServiceTest {

    @TempDir
    Path tempDir;

    private final UploadValidationService service = createService();

    private UploadValidationService createService() {
        UploadValidationService validator = new UploadValidationService();
        try {
            var field = UploadValidationService.class.getDeclaredField("maxSizeBytes");
            field.setAccessible(true);
            field.set(validator, 1024L * 1024L);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException(ex);
        }
        return validator;
    }

    @Test
    void shouldAcceptValidPngAndPdfMagicBytes() throws Exception {
        Path pngFile = tempDir.resolve("sample.png");
        Files.write(pngFile, new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A});
        MediaUploadCommand pngCmd = service.validateAndPrepare(pngFile, "sample.png", "image/png", 8);
        assertTrue(pngCmd.targetFileName().endsWith(".png"));
        assertEquals("image/png", pngCmd.contentType());

        Path pdfFile = tempDir.resolve("cv.pdf");
        Files.write(pdfFile, "%PDF-1.7\n...".getBytes());
        MediaUploadCommand pdfCmd = service.validateAndPrepare(pdfFile, "cv.pdf", "application/pdf", 12);
        assertTrue(pdfCmd.targetFileName().endsWith(".pdf"));
    }

    @Test
    void shouldRejectSpoofedMagicBytesAndUnsupportedTypes() throws Exception {
        Path fakePng = tempDir.resolve("fake.png");
        Files.writeString(fakePng, "not-a-real-png");
        assertThrows(BusinessRuleException.class,
                () -> service.validateAndPrepare(fakePng, "fake.png", "image/png", 14));

        Path exe = tempDir.resolve("virus.exe");
        Files.writeString(exe, "MZ...");
        assertThrows(BusinessRuleException.class,
                () -> service.validateAndPrepare(exe, "virus.exe", "application/octet-stream", 5));
    }

    @Test
    void shouldRejectEmptyOrOversizedFile() throws Exception {
        Path empty = tempDir.resolve("empty.png");
        Files.write(empty, new byte[0]);
        assertThrows(BusinessRuleException.class,
                () -> service.validateAndPrepare(empty, "empty.png", "image/png", 0));

        Path png = tempDir.resolve("big.png");
        Files.write(png, new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47});
        assertThrows(BusinessRuleException.class,
                () -> service.validateAndPrepare(png, "big.png", "image/png", 5_000_000L));
    }
}
