package com.agriplatform.shared;

import java.io.InputStream;

/** One store for uploaded files, so four groups do not write four (docs/contracts.md, section 4). Keep only the key in your table. */
public interface FileStore {

    /** Checks the type and size, saves the file under a new name, and answers its key. 400 FILE_TYPE or FILE_TOO_LARGE. */
    String save(String module, String contentType, long size, InputStream content);

    /** 404 when there is no such file. The caller closes {@code content}. */
    StoredFile open(String fileKey);

    record StoredFile(String contentType, long size, InputStream content) {}
}
