package com.videoapp.backend.domain.model;

import java.util.List;

public record DriveFolderContent(
        String folderId,
        String folderName,
        List<DriveVideoFile> files
) {
}
