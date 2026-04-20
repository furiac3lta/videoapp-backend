package com.videoapp.backend.infrastructure.util;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class GoogleDriveUrlHelper {

    private static final Pattern FILE_PATTERN = Pattern.compile("/d/([a-zA-Z0-9_-]+)");
    private static final Pattern OPEN_ID_PATTERN = Pattern.compile("[?&]id=([a-zA-Z0-9_-]+)");
    private static final Pattern UC_ID_PATTERN = Pattern.compile("/uc\\?.*id=([a-zA-Z0-9_-]+)");

    private GoogleDriveUrlHelper() {
    }

    public static Optional<String> extractFileId(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            return Optional.empty();
        }

        return find(rawUrl, FILE_PATTERN)
                .or(() -> find(rawUrl, OPEN_ID_PATTERN))
                .or(() -> find(rawUrl, UC_ID_PATTERN));
    }

    public static String toEmbedUrl(String rawUrl) {
        return extractFileId(rawUrl)
                .map(fileId -> "https://drive.google.com/file/d/" + fileId + "/preview")
                .orElse(rawUrl);
    }

    private static Optional<String> find(String rawUrl, Pattern pattern) {
        Matcher matcher = pattern.matcher(rawUrl);
        if (matcher.find()) {
            return Optional.ofNullable(matcher.group(1));
        }
        return Optional.empty();
    }
}
