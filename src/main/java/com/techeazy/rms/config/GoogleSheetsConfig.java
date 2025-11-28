package com.techeazy.rms.config;


import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.HttpRequestInitializer;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.SheetsScopes;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.ResourceLoader;

import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.util.Collections;

@Configuration
@Slf4j
@RequiredArgsConstructor
public class GoogleSheetsConfig {

    private final ResourceLoader resourceLoader;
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


    public Sheets getSheetsInstance() throws GeneralSecurityException, IOException {
        // Initialize the HTTP transport
        final NetHttpTransport HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport();

        // Load the service account credentials
        GoogleCredentials googleCredentials = GoogleCredentials
                .fromStream(this.getFileAsStream())
                .createScoped(Collections.singleton(SheetsScopes.SPREADSHEETS));

        // Use the credentials to create a HttpCredentialsAdapter
        HttpRequestInitializer requestInitializer = new HttpCredentialsAdapter(googleCredentials);

        // Build the Sheets service
        return new Sheets.Builder(HTTP_TRANSPORT, JSON_FACTORY, requestInitializer)
                .setApplicationName(APPLICATION_NAME)
                .build();
    }
}