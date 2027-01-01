package com.agriplatform.shared;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** docs/contracts.md, section 4: PDF, PNG and JPEG only, at most 5 MB, and the key is ours, never the person's file name. */
class LocalFileStoreTest {

    @TempDir Path folder;

    @Test
    void aPdfIsSavedAndOpened() throws Exception {
        var store = new LocalFileStore(folder);
        byte[] pdf = "%PDF-1.4 sample".getBytes();
        String key = store.save("documents", "application/pdf", pdf.length, new ByteArrayInputStream(pdf));
        assertThat(key).startsWith("documents/").endsWith(".pdf");
        try (var file = store.open(key).content()) {
            assertThat(file.readAllBytes()).isEqualTo(pdf);
        }
    }

    @Test
    void aWrongTypeOrAnUnknownKeyIsRefused() {
        var store = new LocalFileStore(folder);
        assertThatThrownBy(() -> store.save("documents", "text/plain", 1, new ByteArrayInputStream(new byte[1])))
                .satisfies(t -> assertThat(((ApiException) t).error()).isEqualTo("FILE_TYPE"));
        assertThatThrownBy(() -> store.save("documents", "image/png", LocalFileStore.MAX_SIZE + 1, new ByteArrayInputStream(new byte[1])))
                .satisfies(t -> assertThat(((ApiException) t).error()).isEqualTo("FILE_TOO_LARGE"));
        assertThatThrownBy(() -> store.open("../../etc/passwd"))
                .satisfies(t -> assertThat(((ApiException) t).error()).isEqualTo("NOT_FOUND"));
    }
}
