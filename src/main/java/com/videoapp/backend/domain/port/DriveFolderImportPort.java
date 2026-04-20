package com.videoapp.backend.domain.port;

import com.videoapp.backend.domain.model.DriveVideoFile;
import com.videoapp.backend.domain.model.DriveFolderContent;

import java.util.List;

public interface DriveFolderImportPort {

    List<DriveVideoFile> listVideosFromFolder(String folderUrl, String requesterEmail);

    DriveFolderContent getFolderContent(String folderUrl, String requesterEmail);
}
