// Old for Google Drive. Using oauth2 and Giving deprecated warning.


//package com.techeazy.githubservice.config;
//
//
//import com.google.api.client.auth.oauth2.Credential;
////import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
////import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
//import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
//import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
//import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
//import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
//import com.google.api.client.http.HttpRequestInitializer;
//import com.google.api.client.http.javanet.NetHttpTransport;
//import com.google.api.client.json.JsonFactory;
//import com.google.api.client.json.gson.GsonFactory;
//import com.google.api.client.util.store.FileDataStoreFactory;
//import com.google.api.services.drive.Drive;
//import com.google.api.services.drive.DriveScopes;
//
//
//import java.io.*;
//import java.security.GeneralSecurityException;
//import java.util.Collections;
//import java.util.List;
//import java.util.concurrent.ExecutorService;
//import java.util.concurrent.Executors;
//
//import com.google.auth.http.HttpCredentialsAdapter;
//import com.google.auth.oauth2.GoogleCredentials;
//import org.springframework.stereotype.Component;
//
//@Component
//public class GoogleDriveConfig {
//
//    private static final String APPLICATION_NAME = "spring-app";
//
//    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
//
//    private static final String TOKENS_DIRECTORY_PATH = "src/main/resources/tokens";
//
//    private static final List<String> SCOPES =
//            Collections.singletonList(DriveScopes.DRIVE);
//
//
////    private static final String CREDENTIALS_FILE_PATH = "/credentials.json";
//
//    private static final String CREDENTIALS_FILE_PATH = "src/main/resources/dev-project-435310-59e7620d5ee2.json";
//
////    private static Credential getCredentials(final NetHttpTransport HTTP_TRANSPORT) throws IOException {
////        // Load client secrets
////        InputStream in = GoogleDriveConfig.class.getResourceAsStream(CREDENTIALS_FILE_PATH);
////        if (in == null) {
////            throw new FileNotFoundException("Resource not found: " + CREDENTIALS_FILE_PATH);
////        }
////        GoogleClientSecrets clientSecrets = GoogleClientSecrets.load(JSON_FACTORY, new InputStreamReader(in));
////
////        // Build flow for user authorization request
////        GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(
////                HTTP_TRANSPORT, JSON_FACTORY, clientSecrets, SCOPES)
////                .setDataStoreFactory(new FileDataStoreFactory(new java.io.File(TOKENS_DIRECTORY_PATH)))
////                .setAccessType("offline")
////                .build();
////
////        // Run OAuth flow in a separate thread
////        ExecutorService executor = Executors.newSingleThreadExecutor();
////        executor.submit(() -> {
////            try {
////                LocalServerReceiver receiver = new LocalServerReceiver.Builder().setPort(8888).build();
////                credential = new AuthorizationCodeInstalledApp(flow, receiver).authorize("user");
////                System.out.println("Authorization completed successfully.");
////            } catch (Exception e) {
////                e.printStackTrace();
////            }
////        });
////
////        // You can return null for now or handle it based on your application's requirements
////        // The 'credential' will be populated once the OAuth flow is completed
////        return null;
////    }
//
////    private static Credential getCredentials(final NetHttpTransport HTTP_TRANSPORT) throws IOException {
////        InputStream in = GoogleDriveConfig.class.getResourceAsStream(CREDENTIALS_FILE_PATH);
////        if (in == null) {
////            throw new FileNotFoundException("Resource not found: " + CREDENTIALS_FILE_PATH);
////        }
////
////        GoogleCredential credential = GoogleCredential.fromStream(in)
////                .createScoped(Collections.singleton(DriveScopes.DRIVE));
////
////        return credential;
////    }
////
////    public Drive getInstance() throws GeneralSecurityException, IOException {
////        // Build a new authorized API client service.
////        final NetHttpTransport HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport();
////        Drive service = new Drive.Builder(HTTP_TRANSPORT, JSON_FACTORY, getCredentials(HTTP_TRANSPORT))
////                .setApplicationName(APPLICATION_NAME)
////                .build();
////        return service;
////    }
//}

package com.techeazy.rms.config;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.HttpRequestInitializer;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.util.Collections;

@Configuration
@Slf4j
@RequiredArgsConstructor
public class GoogleDriveConfig {
    private  final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();

    @Value("${google.app.name:spring-app}")
    private String APPLICATION_NAME;

    @Value("${google.app.credentialFileName:service-account-credentialFile.json}")
    private String credentialFileName;

    public InputStream getFileAsStream() {
        try{
            ClassPathResource resource = new ClassPathResource(credentialFileName);
            return resource.getInputStream();
        }catch (Exception e){
            e.printStackTrace();
            log.info("Error while loading credential file ::: {} ", e.getMessage());
            //throw  new GlobalException(e.getMessage());
            return null;
        }
    }

    public Drive getInstance() throws GeneralSecurityException, IOException {
        // Initialize the HTTP transport
        final NetHttpTransport HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport();

        // Load the service account credentials
        GoogleCredentials googleCredentials = GoogleCredentials
                .fromStream(this.getFileAsStream())
                .createScoped(Collections.singleton(DriveScopes.DRIVE));

        // Use the credentials to create a HttpCredentialsAdapter
        HttpRequestInitializer requestInitializer = new HttpCredentialsAdapter(googleCredentials);

        // Build the Drive service
        return new Drive.Builder(HTTP_TRANSPORT, JSON_FACTORY, requestInitializer)
                .setApplicationName(APPLICATION_NAME)
                .build();
    }
}