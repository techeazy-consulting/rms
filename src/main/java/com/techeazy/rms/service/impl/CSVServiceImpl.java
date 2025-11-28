package com.techeazy.rms.service.impl;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.bean.CsvToBeanBuilder;
import com.techeazy.dms.exception.BadRequestException;
import com.techeazy.rms.model.enumeration.ParticipantField;
import com.techeazy.rms.service.CSVService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class CSVServiceImpl implements CSVService {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();


    @Override
    public List<Map<String, String>> parseCsv(MultipartFile file) {
        List<Map<String, String>> csvData = new ArrayList<>();

        try (BufferedReader fileReader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));
             CSVReader csvReader = new CSVReaderBuilder(fileReader).withSkipLines(1).build()) {

            // Read the CSV headers
            String[] headers = csvReader.readNext();

            // Parse the CSV records (rows)
            List<String[]> records = csvReader.readAll();
            for (String[] record : records) {
                Map<String, String> rowData = new HashMap<>();
                for (int i = 0; i < headers.length; i++) {
                    rowData.put(normalizeHeaderName(headers[i]), record[i]);
                }
                csvData.add(rowData);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return csvData;
    }

    @Override
    public List<Map<ParticipantField, String>> parseCampaignCsv(MultipartFile file) {
        List<Map<ParticipantField, String>> csvData = new ArrayList<>();

        try (
                BufferedReader fileReader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));
                CSVReader csvReader = new CSVReaderBuilder(fileReader).build()
        ) {
            // Read headers
            String[] headers = csvReader.readNext();
            ParticipantField[] enumHeaders = new ParticipantField[headers.length];

            for (int i = 0; i < headers.length; i++) {
                enumHeaders[i] = ParticipantField.fromHeader(headers[i]);
            }

            // Read records
            List<String[]> records = csvReader.readAll();
            for (String[] record : records) {
                try {
                    Map<ParticipantField, String> rowData = new HashMap<>();
                    for (int i = 0; i < enumHeaders.length; i++) {
                        ParticipantField field = enumHeaders[i];
                        if (field != null && i < record.length) {
                            rowData.put(field, record[i]);
                        }
                    }

                    // Check if email exists and is not blank
                    String email = rowData.get(ParticipantField.PARTICIPANT_EMAIL);
                    if (email != null && !email.trim().isEmpty()) {
                        csvData.add(rowData);
                    }

                } catch (Exception e) {
                    log.error("Error while parsing CSV record: {} :: {}", record, e.getMessage());
                }
            }

        } catch (Exception e) {
            log.error("Error while parsing CSV file: {} :: {}", file.getOriginalFilename(), e.getMessage());
            throw new RuntimeException(e.getMessage());
        }

        return csvData;
    }

    public  <T> List<T> parseAndValidateCsv(
            MultipartFile file,
            Class<T> dtoClass,
            List<String> failureMessages
    ) {
        try (var reader = new InputStreamReader(file.getInputStream())) {

            List<T> dtos = new CsvToBeanBuilder<T>(reader)
                    .withType(dtoClass)
                    .withIgnoreLeadingWhiteSpace(true)
                    .build()
                    .parse();

            List<T> validDtos = new ArrayList<>();

            for (int i = 0; i < dtos.size(); i++) {
                T dto = dtos.get(i);
                Set<ConstraintViolation<T>> violations = validator.validate(dto);

                if (violations.isEmpty()) {
                    validDtos.add(dto);
                } else {
                    String errorMessage = violations.stream()
                            .map(ConstraintViolation::getMessage)
                            .collect(Collectors.joining(", "));
                    failureMessages.add("Row " + (i + 1) + ": " + errorMessage);
                }
            }

            return validDtos;

        } catch (Exception e) {
            throw new RuntimeException("Failed to parse and validate CSV file", e);
        }
    }


    private String normalizePhoneNumber(String phoneNumber) {
        // Remove all non-digit characters like spaces, hyphens, etc.
        phoneNumber = phoneNumber.replaceAll("[^0-9]", "");

        // Remove leading zero or '91' if present at the start
        if (phoneNumber.startsWith("0")) {
            phoneNumber = phoneNumber.substring(1);
        } else if (phoneNumber.startsWith("91")) {
            phoneNumber = phoneNumber.substring(2);
        }

        // If the phone number is still 10 digits long after removing leading 91 or 0, add +91
        if (phoneNumber.length() == 10) {
            return "+91" + phoneNumber;
        }

        // If the phone number is not 10 digits after processing, return it as invalid.
        throw new BadRequestException("Invalid phone number format: " + phoneNumber);
    }

    private String normalizeHeaderName(String headerName) {
        return headerName.toLowerCase().replace(" ", "_");
    }
}

