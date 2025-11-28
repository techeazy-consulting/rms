package com.techeazy.rms.service;


import com.techeazy.dms.entity.Response;
import org.springframework.web.multipart.MultipartFile;


public interface GoogleDriveService {

     public Response getAllFiles(Boolean shared, String objectType) ;

     public Response getAllFilesInFolderById(String folderUrl);

     public Response downloadFile(MultipartFile file) ;

     public  String getImageInBase64ById(String fileUrl) ;
}
