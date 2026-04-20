package com.videoapp.backend.domain.model;

public record DriveVideoFile(
        String fileId,
        String name,
        String webViewUrl,
        String thumbnailUrl,
        String mimeType
) {
}
