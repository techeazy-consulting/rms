package com.techeazy.rms.service;

import com.google.api.services.sheets.v4.model.ValueRange;
import com.techeazy.rms.config.GoogleSheetsConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class GoogleSheetsManager {
    private final GoogleSheetsConfig googleSheetsConfig;

    public List<List<Object>> getSheetData(String spreadsheetId, String range) throws IOException, GeneralSecurityException {
        ValueRange response = googleSheetsConfig.getSheetsInstance().spreadsheets().values()
                .get(spreadsheetId, range)
                .execute();

        return response.getValues();
    }

    public List<Map<String, Object>> getFormattedSheetData(String spreadsheetId, String dataRange) throws IOException, GeneralSecurityException {

        // Fetch the headers from the first row
        String headerRange = "Sheet1!A1:Z1";
        ValueRange headerResponse = googleSheetsConfig.getSheetsInstance().spreadsheets().values()
                .get(spreadsheetId, headerRange)
                .execute();

        List<Object> headers = headerResponse.getValues() != null ? headerResponse.getValues().get(0) : new ArrayList<>();

        // Fetch the data starting from the specified range (e.g., A3:Z)
        ValueRange dataResponse = googleSheetsConfig.getSheetsInstance().spreadsheets().values()
                .get(spreadsheetId, dataRange)
                .execute();

        List<List<Object>> data = dataResponse.getValues();
        List<Map<String, Object>> formattedData = new ArrayList<>();

        if (data == null || data.isEmpty()) {
            log.info("Data not found for sheetId ::: {}  ", spreadsheetId);
            return formattedData;
        }

        //If range is started from row 1 then i get headers map which i dont want.Handle this condition as well
        //data.remove(0);

        // Map each row to the headers
        for (List<Object> row : data) {
            Map<String, Object> rowMap = new HashMap<>();
            for (int i = 0; i < headers.size(); i++) {
                String columnName = headers.get(i).toString();
                Object columnValue = (i < row.size()) ? row.get(i) : ""; // Handle empty cells
                rowMap.put(columnName, columnValue);
            }
            formattedData.add(rowMap);
        }

        return formattedData;
    }

    // another approach is to download the sheet as a csv file and then read it(Will reduce apis calls n/2 )


}
