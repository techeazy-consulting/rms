package com.techeazy.rms.service.impl;

import com.google.api.services.drive.Drive;
import com.google.api.services.drive.model.File;
import com.google.api.services.drive.model.FileList;
import com.techeazy.rms.config.GoogleDriveConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GoogleDriveManager {

    private final GoogleDriveConfig googleDriveConfig;

    public File getFileMetadata(String fileId) {
        try {
            return googleDriveConfig.getInstance().files().get(fileId).execute();
        } catch (IOException | GeneralSecurityException e) {
            throw new RuntimeException(e);
        }
    }

//    public List<File> findAll() {
//        try {
//            FileList result = googleDriveConfig
//                    .getInstance()
//                    .files()
//                    .list()
//                    .setFields("nextPageToken, files(id, name, size, thumbnailLink, shared)")
//                    .execute();
//            return result.getFiles();
//        } catch (IOException | GeneralSecurityException e) {
//            throw new RuntimeException(e);
//        }
//    }

//    public List<File> findAll(Boolean shared, String objectType) {
//        List<File> files = new ArrayList<>();
//        StringBuilder queryBuilder = new StringBuilder();
//        if(objectType!=null){
//            if ("folder".equalsIgnoreCase(objectType)) {
//                queryBuilder.append("mimeType = 'application/vnd.google-apps.folder'");
//            } else if ("file".equalsIgnoreCase(objectType)) {
//                queryBuilder.append("mimeType != 'application/vnd.google-apps.folder'");
//            }
//        }
//
//        try {
//            Drive.Files.List request = googleDriveConfig
//                    .getInstance()
//                    .files()
//                    .list()
//                    .setFields("nextPageToken, files(id, name, size, thumbnailLink, shared)");
//
//
//            FileList execute = request.setQ(queryBuilder.toString()).execute();
//
//            if(shared==null){
//                return execute.getFiles();
//            }else if(shared){
//                List<File> fileList =  execute.getFiles();
//                for(File file : fileList){
//                     if((Boolean) file.get("shared")){
//                         files.add(file);
//                     }
//                }
//            }else{
//                List<File> fileList =  execute.getFiles();
//                for(File file : fileList){
//                    if(!(Boolean) file.get("shared")){
//                        files.add(file);
//                    }
//                }
//            }
//
//            return files;
//        } catch (IOException | GeneralSecurityException e) {
//            throw new RuntimeException(e);
//        }
//    }

    public List<File> findAll(Boolean shared, String objectType) {
        List<File> files = new ArrayList<>();
        StringBuilder queryBuilder = new StringBuilder();

        // Build the query for object type (folder or file)
        if (objectType != null) {
            if ("folder".equalsIgnoreCase(objectType)) {
                queryBuilder.append("mimeType = 'application/vnd.google-apps.folder'");
            } else if ("file".equalsIgnoreCase(objectType)) {
                queryBuilder.append("mimeType != 'application/vnd.google-apps.folder'");
            }
        }

        try {
            // Build the request and set fields
            Drive.Files.List request = googleDriveConfig
                    .getInstance()
                    .files()
                    .list()
                    .setFields("nextPageToken, files(id, name, size, thumbnailLink, shared)")
                    .setQ(queryBuilder.toString());

            // Execute the request and retrieve the file list
            FileList result = request.execute();
            List<File> fileList = result.getFiles();

            // Filter by shared status if needed
            if (shared != null) {
                files = fileList.stream()
                        .filter(file -> shared.equals(file.getShared()))
                        .collect(Collectors.toList());
            } else {
                files = fileList; // No shared filter, return all files
            }

            return files;
        } catch (IOException | GeneralSecurityException e) {
            throw new RuntimeException(e);
        }
    }


    public List<File> findAllFilesInFolderById(String folderId) {
        try {
            folderId = folderId == null ? "root" : folderId;
            String query = "'" + folderId + "' in parents";
            FileList result = googleDriveConfig
                    .getInstance()
                    .files()
                    .list()
                    .setQ(query)
                    .setPageSize(10)
                    .setFields("nextPageToken, files(id, name, size, thumbnailLink, shared)")
                    .execute();
            return result.getFiles();
        } catch (IOException | GeneralSecurityException e) {
            throw new RuntimeException(e);
        }
    }

    public List<File> findAllFoldersInFolderById(String folderId) {
        try {

            String query = String.format("'%s' in parents and mimeType = 'application/vnd.google-apps.folder' and trashed = false", folderId);

            return googleDriveConfig.getInstance()
                    .files()
                    .list()
                    .setQ(query)
                    .setSpaces("drive")
                    .setFields("nextPageToken, files(id, name)")
                    .execute().getFiles();

        } catch (IOException | GeneralSecurityException e) {
            throw new RuntimeException(e);
        }
    }


    public void download(String fileId, OutputStream outputStream) {
        try {
            googleDriveConfig.getInstance().files().get(fileId).executeMediaAndDownloadTo(outputStream);
        } catch (IOException | GeneralSecurityException e) {
            throw new RuntimeException(e);
        }
    }

    public InputStream getFileById(String fileId) {
        try {
            return googleDriveConfig.getInstance().files().get(fileId).executeMediaAsInputStream();
        } catch (GeneralSecurityException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    public InputStream getGoogleSheetAsCSVById(String fileId) {
        try {
            return googleDriveConfig.getInstance().files().export(fileId, "text/csv").executeMediaAsInputStream();
        } catch (GeneralSecurityException | IOException e) {
            throw new RuntimeException(e);
        }
    }


    public String findFolderInRoot(String folderName) {
        try {
            // Define query for folders in the root directory
            String query = "mimeType = 'application/vnd.google-apps.folder' and trashed = false and name = '" + folderName + "' and 'root' in parents";

            // Search for folder in root directory
            FileList result = googleDriveConfig.getInstance()
                    .files()
                    .list()
                    .setQ(query)
                    .setSpaces("drive")
                    .setFields("files(id, name)")
                    .execute();

            // Return the folder ID if found
            for (File file : result.getFiles()) {
                if (file.getName().equalsIgnoreCase(folderName)) {
                    return file.getId();
                }
            }
            return null; // Folder not found in root

        } catch (IOException | GeneralSecurityException e) {
            e.printStackTrace();
            return null;
        }
    }


//    private Permission setPermission(PermissionDetails permissionDetails) {
//        Permission permission = new Permission();
//
//        if (!permissionDetails.getEmailAddress().isEmpty()) {
//            permission.setEmailAddress(permissionDetails.getEmailAddress());
//        }
//
//        return permission
//                .setType(permissionDetails.getType())
//                .setRole(permissionDetails.getRole());
//    }

//    public void createPermissionForEmail(String id, PermissionDetails permissionDetails) {
//        Permission permission = setPermission(permissionDetails);
//
//        try {
//            googleDriveConfig.getInstance()
//                    .permissions()
//                    .create(id, permission)
//                    .execute();
//        } catch (IOException | GeneralSecurityException e) {
//            throw new RuntimeException(e);
//        }
//    }



//    public String uploadFile(MultipartFile multipartFile, String folderName, PermissionDetails permissionDetails) {
//        if (multipartFile == null) return null;
//
//        File file = new File();
//        file.setParents(Collections.singletonList(getFolderId(folderName)));
//        file.setName(multipartFile.getOriginalFilename());
//
//        try {
//            File uploadedFile = googleDriveConfig
//                    .getInstance()
//                    .files()
//                    .create(file, new InputStreamContent(multipartFile.getContentType(), new ByteArrayInputStream(multipartFile.getBytes())))
//                    .setFields("id")
//                    .execute();
//
//            if (!"private".equals(permissionDetails.getType()) && !"private".equals(permissionDetails.getRole())) {
//                googleDriveConfig
//                        .getInstance()
//                        .permissions()
//                        .create(uploadedFile.getId(), setPermission(permissionDetails));
//            }
//
//            return uploadedFile.getId();
//        } catch (IOException | GeneralSecurityException e) {
//            throw new RuntimeException(e);
//        }
//    }

//    public String getFolderId(String folderName) {
//        String parentId = null;
//
//        for (String name : folderName.split("/")) {
//            parentId = findOrCreateFolder(parentId, name);
//        }
//
//        return parentId;
//    }

//    public File findFolderById(String folderId) {
//        try {
//            return googleDriveConfig.getInstance().files().get(folderId).execute();
//        } catch (IOException | GeneralSecurityException e) {
//            throw new RuntimeException(e);
//        }
//    }

//    private String findOrCreateFolder(String parentId, String folderName) {
//        String folderId = findFolderById(parentId, folderName);
//
//        if (folderId != null) {
//            return folderId;
//        }
//
//        File folder = new File();
//        folder.setMimeType("application/vnd.google-apps.folder");
//        folder.setName(folderName);
//
//        if (parentId != null) {
//            folder.setParents(Collections.singletonList(parentId));
//        }
//
//        try {
//            return googleDriveConfig.getInstance()
//                    .files().create(folder).setFields("id").execute().getId();
//        } catch (IOException | GeneralSecurityException e) {
//            throw new RuntimeException(e);
//        }
//    }

//    private String findFolderById(String parentId, String folderName) {
//        String folderId = null;
//        String pageToken = null;
//
//        do {
//            String query = " mimeType = 'application/vnd.google-apps.folder' ";
//
//            query = parentId == null ? query + " and 'root' in parents" :
//                    query + " and '" + parentId + "' in parents";
//
//            try {
//                FileList result = googleDriveConfig.getInstance()
//                        .files()
//                        .list()
//                        .setQ(query)
//                        .setSpaces("drive")
//                        .setFields("nextPageToken, files(id, name)")
//                        .setPageToken(pageToken)
//                        .execute();
//                for (File file : result.getFiles()) {
//                    if (file.getName().equalsIgnoreCase(folderName)) {
//                        folderId = file.getId();
//                    }
//                }
//                pageToken = result.getNextPageToken();
//            } catch (IOException | GeneralSecurityException e) {
//                throw new RuntimeException(e);
//            }
//
//        } while (pageToken != null && folderName == null);
//
//        return folderId;
//    }

    public void deleteFileOrFolderById(String id) {
        try {
            googleDriveConfig.getInstance().files().delete(id).execute();
        } catch (IOException | GeneralSecurityException e) {
            throw new RuntimeException(e);
        }
    }

//    public InputStream getFileAsInputStream(String fileID) {
//        try {
//            return googleDriveConfig.getInstance()
//                    .files()
//                    .get(fileID)
//                    .executeMediaAsInputStream();
//        } catch (IOException | GeneralSecurityException e) {
//            throw new RuntimeException(e);
//        }
//    }

//    public void copy(String fileId, String folderId) {
//
//        if (folderId == null) {
//            throw new RuntimeException("Folder not found.");
//        }
//
//        try {
//            googleDriveConfig
//                    .getInstance()
//                    .files()
//                    .copy(fileId, new File().setParents(List.of(folderId)))
//                    .execute();
//        } catch (IOException | GeneralSecurityException e) {
//            throw new RuntimeException(e);
//        }
//    }

//    public void move(String fileId, String folderId) {
//
//        if (folderId == null) {
//            throw new RuntimeException("Folder not found.");
//        }
//
//        try {
//            File file = googleDriveConfig.getInstance()
//                    .files()
//                    .get(fileId)
//                    .setFields("parents")
//                    .execute();
//
//            StringBuilder previousParents = new StringBuilder();
//            file.getParents().forEach(parent -> {
//                previousParents.append(parent);
//                previousParents.append(',');
//            });
//
//            googleDriveConfig.getInstance().files().update(fileId, null)
//                    .setAddParents(folderId)
//                    .setRemoveParents(previousParents.toString())
//                    .setFields("id, parents")
//                    .execute();
//
//        } catch (IOException | GeneralSecurityException e) {
//            throw new RuntimeException(e);
//        }
//    }

//    public String createFolder(String folderName, String parentId) {
//
//        File fileMetadata = new File();
//
//        if (parentId != null) {
//            fileMetadata.setParents(List.of(parentId));
//        }
//
//        fileMetadata.setName(folderName);
//        fileMetadata.setMimeType("application/vnd.google-apps.folder");
//
//        try {
//
//            return googleDriveConfig
//                    .getInstance()
//                    .files()
//                    .create(fileMetadata)
//                    .setFields("id")
//                    .execute()
//                    .getId();
//
//        } catch (IOException | GeneralSecurityException e) {
//            throw new RuntimeException(e);
//        }
//    }
}
