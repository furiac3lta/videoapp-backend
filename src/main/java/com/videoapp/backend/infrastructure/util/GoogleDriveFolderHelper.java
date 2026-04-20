package com.videoapp.backend.infrastructure.util;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class GoogleDriveFolderHelper {

    private static final Pattern FOLDER_PATTERN = Pattern.compile("/folders/([a-zA-Z0-9_-]+)");
    private static final Pattern ID_PATTERN = Pattern.compile("[?&]id=([a-zA-Z0-9_-]+)");

    private GoogleDriveFolderHelper() {
    }

    public static Optional<String> extractFolderId(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            return Optional.empty();
        }

        String normalized = rawUrl.trim();
        if (normalized.matches("[a-zA-Z0-9_-]{10,}")) {
            return Optional.of(normalized);
        }

        return find(normalized, FOLDER_PATTERN).or(() -> find(normalized, ID_PATTERN));
    }

    private static Optional<String> find(String rawUrl, Pattern pattern) {
        Matcher matcher = pattern.matcher(rawUrl);
        if (matcher.find()) {
            return Optional.ofNullable(matcher.group(1));
        }
        return Optional.empty();
    }
}
