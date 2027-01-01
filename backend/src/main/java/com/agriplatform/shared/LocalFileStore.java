package com.agriplatform.shared;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * {@link FileStore} in a local folder that is not in git ({@code app.files-dir}). The key is made here, never from the person's
 * own file name: {@code <module>/<uuid>.<pdf|png|jpg>}.
 */
@Component
class LocalFileStore implements FileStore {

    static final long MAX_SIZE = 5L * 1024 * 1024;

    private static final Map<String, String> TYPES = Map.of("application/pdf", "pdf", "image/png", "png", "image/jpeg", "jpg");
    private static final Map<String, String> BY_EXTENSION = Map.of("pdf", "application/pdf", "png", "image/png", "jpg", "image/jpeg");
    private static final Pattern MODULE = Pattern.compile("[a-z]{2,20}");
    private static final Pattern KEY = Pattern.compile("[a-z]{2,20}/[0-9a-f-]{36}\\.(pdf|png|jpg)");

    private final Path root;

    LocalFileStore(@Value("${app.files-dir:files}") Path root) {
        this.root = root.toAbsolutePath().normalize();
    }

    @Override
    public String save(String module, String contentType, long size, InputStream content) {
        String extension = contentType == null ? null : TYPES.get(contentType.toLowerCase());
        if (extension == null) throw ApiException.of(ErrorCode.FILE_TYPE, "Only PDF, PNG and JPEG files");
        if (size > MAX_SIZE) throw ApiException.of(ErrorCode.FILE_TOO_LARGE, "At most 5 MB");
        if (module == null || !MODULE.matcher(module).matches()) throw new IllegalArgumentException("Not a module name: " + module);

        try {
            byte[] bytes = content.readNBytes((int) MAX_SIZE + 1);
            if (bytes.length > MAX_SIZE) throw ApiException.of(ErrorCode.FILE_TOO_LARGE, "At most 5 MB");
            String key = module + "/" + UUID.randomUUID() + "." + extension;
            Path target = root.resolve(key);
            Files.createDirectories(target.getParent());
            Files.write(target, bytes);
            return key;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public StoredFile open(String fileKey) {
        if (fileKey == null || !KEY.matcher(fileKey).matches()) throw ApiException.notFound("File");
        Path file = root.resolve(fileKey);
        if (!Files.isRegularFile(file)) throw ApiException.notFound("File");
        try {
            String extension = fileKey.substring(fileKey.lastIndexOf('.') + 1);
            return new StoredFile(BY_EXTENSION.get(extension), Files.size(file), Files.newInputStream(file));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
