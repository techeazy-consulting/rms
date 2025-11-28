package com.techeazy.rms.service.impl;

import com.google.api.services.drive.model.File;
import com.techeazy.dms.entity.Response;
import com.techeazy.rms.service.CSVService;
import com.techeazy.rms.service.GoogleDriveManager;
import com.techeazy.rms.service.GoogleDriveService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RequiredArgsConstructor
@Service
@Slf4j
public class GoogleDriveServiceImpl implements GoogleDriveService {
    private static final String DIRECTORY_PATH = "E:\\Downloads\\SpringBoot\\";

    private final GoogleDriveManager googleDriveManager ;

    private final CSVService csvService;


//    @Override
//    public  Response getAllFiles()  {
//          log.info("getFiles service has started ::: {} ", new Date());
//          try{
//              List<File> files = googleDriveManager.findAll();
//              log.info("getFiles service has ended ::: {} ", new Date());
//              return new Response("Files Retrieved Successfully", files);
//          }catch (Exception e){
//               log.error("Error in getFiles service ::: {} " ,e.getMessage()) ;
//               e.printStackTrace();
//               throw new RuntimeException(e.getMessage());
//          }
//    }


    @Override
    public Response getAllFiles(Boolean shared, String objectType)  {
        log.info("getFiles service has started ::: {} ", new Date());
        try{
            List<File> files = googleDriveManager.findAll(shared, objectType);
            log.info("getFiles service has ended ::: {} ", new Date());
            return new Response("Files Retrieved Successfully", files);
        }catch (Exception e){
            log.error("Error in getFiles service ::: {} " ,e.getMessage()) ;
            e.printStackTrace();
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public Response getAllFilesInFolderById(String folderId) {
       try{
           List<File> allFilesInFolderById = this.googleDriveManager.findAllFilesInFolderById(folderId);
           return new Response("Files Retrieved Successfully from the folderId " + folderId + " ", allFilesInFolderById);
       }catch (Exception e){
             e.printStackTrace();
       }
       return null;
    }


    //@Override
    // Method to download a file by its ID
//    public void downloadFile(MultipartFile file) throws IOException, GeneralSecurityException {
//
//        //
////        // Get the file metadata
////        File file = googleDriveConfig.getInstance().files().get(fileId).execute();
////        System.out.println(file.getName());
////
////
////        // Open the output stream where the file will be saved
////        try (OutputStream outputStream = new FileOutputStream("E:\\Downloads\\SpringBoot\\" + file.getName())) {
////            // Download the file content and write it to the destination
////            googleDriveConfig.getInstance().files().get(fileId).executeMediaAndDownloadTo(outputStream);
////            System.out.println("File '" + file.getName() + "' downloaded successfully.");
////        }
//
//        String directoryPath = "E:\\Downloads\\SpringBoot\\";
//
//        List<Map<String, String>> parsedData = this.csvService.parseCsv(file);
//
//        File folder = new File(directoryPath);
//        ;
//
//        for (Map<String, String> row : parsedData) {
//            System.out.println(row);
//
//            String folderName = row.get("First Name") + "_" + row.get("Last Name");
//
//            // Create a File object representing the folder
//             folder = new File(directoryPath + folderName);
//
//            // Check if the folder already exists, if not, create it
//            if (!folder.exists()) {
//                if (folder.mkdirs()) {
//                    log.info("folder created successfully {} " , folderName);
//                } else {
//                    log.error("failed to create folder {} " , folderName);
//                }
//            } else {
//                   log.info("folder already exists {} " , folderName);
//            }
//
//            try{
//                String fileId = getFileId(row.get("Passport Size Photo")) ;
//                com.google.api.services.drive.model.File fileMetadata = googleDriveConfig.getInstance().files().get(fileId).execute();
//                String fileName = fileMetadata.getName();
////                OutputStream outputStream = new FileOutputStream("E:\\Downloads\\SpringBoot\\"+fileName);
//                OutputStream outputStream = new FileOutputStream(folder.getAbsolutePath()+"\\"+fileName);
//
//                googleDriveManager.download(fileId, outputStream);
//                outputStream.close();
//
//            }catch (Exception e) {
//                e.printStackTrace();
//            }
//
//            try{
//                String fileId = getFileId(row.get("Add Resume")) ;
//                com.google.api.services.drive.model.File fileMetadata = googleDriveConfig.getInstance().files().get(fileId).execute();
//                String fileName = fileMetadata.getName();
////                OutputStream outputStream = new FileOutputStream("E:\\Downloads\\SpringBoot\\"+fileName);
//
//                OutputStream outputStream = new FileOutputStream(folder.getAbsolutePath()+"\\"+fileName);
//                googleDriveManager.download(fileId, outputStream);
//                outputStream.close();
//
//            }catch (Exception e) {
//                e.printStackTrace();
//            }
//
//        }
//
//    }


    @Override
    public Response downloadFile(MultipartFile file){
        log.info("downloadFile service has started ::: {} ", new Date());
        List<Map<String, String>> parsedData = csvService.parseCsv(file);
        ExecutorService executorService = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());

        try {
            List<CompletableFuture<Void>> futures = parsedData.stream()
                    .map(row -> CompletableFuture.runAsync(() -> processRow(row), executorService))
                    .toList();

            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        }catch (Exception e){
            log.error("Error in downloadFile service ::: {} " ,e.getMessage()) ;
            e.printStackTrace();
            throw new RuntimeException(e.getMessage());
        }
        finally {
            executorService.shutdown();
        }
        log.info("downloadFile service has ended ::: {} ", new Date());
        return new Response("Files Downloaded Successfully in " + DIRECTORY_PATH + " folder", null);
    }

    @Override
    public String getImageInBase64ById(String fileUrl) {
        try {
            InputStream inputStream = googleDriveManager.getFileById(this.getFileId(fileUrl));
            // Convert InputStream to byte array using plain Java
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                byteArrayOutputStream.write(buffer, 0, bytesRead);
            }
            byte[] fileBytes = byteArrayOutputStream.toByteArray();

            // Encode the byte array into a Base64 string
            return Base64.getEncoder().encodeToString(fileBytes);
        }catch (IOException e){
             log.info("Error in getImageInBase64ById service ::: {} " ,e.toString()) ;
             return null ;
        }
    }


    private void processRow(Map<String, String> row) {
        String folderName = row.get("first_name") + "_" + row.get("last_name");
        Path folderPath = Paths.get(DIRECTORY_PATH, folderName);

        try {
            Files.createDirectories(folderPath);
            log.info("Folder created or already exists: {}", folderName);

            CompletableFuture.allOf(
                    downloadAndSaveFile(this.getFileId(row.get("passport_size_photo")), folderPath),
                    downloadAndSaveFile(this.getFileId(row.get("add_resume")), folderPath)
            ).join();
        } catch (Exception e) {
            log.error("Error processing row for {}: {}", folderName, e.getMessage());
            throw new RuntimeException("Error processing row for " + folderName, e);
        }
    }

    private CompletableFuture<Void> downloadAndSaveFile(String fileId, Path folderPath) {
        return CompletableFuture.runAsync(() -> {
            try {
                File fileMetadata =  googleDriveManager.getFileMetadata(fileId);
                String fileName = fileMetadata.getName();
                Path filePath = folderPath.resolve(fileName);

                try (OutputStream outputStream = Files.newOutputStream(filePath)) {
                    googleDriveManager.download(fileId, outputStream);
                    log.info("File '{}' downloaded successfully to: {}", fileName, filePath);
                }
            } catch (Exception e) {
                log.error("Error downloading file with ID '{}': {}", fileId, e.getMessage());
                throw new RuntimeException("Error downloading file with ID " + fileId, e);
            }
        });
    }

    private String getFileId (String url){
        return url.substring(url.indexOf("id=") + 3);
    }
}
