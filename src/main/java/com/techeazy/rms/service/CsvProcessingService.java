//package com.techeazy.rms.service;
//
//import com.opencsv.bean.CsvToBean;
//import com.opencsv.bean.CsvToBeanBuilder;
//import com.techeazy.dms.entity.CsvProcessingResult;
//import com.techeazy.gateway.dto.UserCsvDto;
//import com.techeazy.gateway.mapper.UserMapper;
//import com.techeazy.gateway.model.User;
//import com.techeazy.gateway.model.enumeration.CsvFileTypes;
//import com.techeazy.gateway.repository.UserRepository;
//import jakarta.validation.ConstraintViolation;
//import jakarta.validation.Validator;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.stereotype.Service;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.io.InputStreamReader;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Set;
//import java.util.stream.Collectors;
//
//@Service
//public class CsvProcessingService {
//
//    Logger log = LoggerFactory.getLogger(CsvProcessingService.class);
//
//    private final Validator validator;
//
//    private final UserRepository userRepository;
//
//    public CsvProcessingService(Validator validator, UserRepository userRepository) {
//        this.validator = validator;
//        this.userRepository = userRepository;
//    }
//
//    public String processCsv(MultipartFile file) {
//        try (InputStreamReader fileReader = new InputStreamReader(file.getInputStream())) {
//            ArrayList<String> errors = new ArrayList<>();
//            int totalRecords = 0;
//            int successCount = 0;
//
//            String fileName = file.getOriginalFilename().toLowerCase();
//            CsvFileTypes fileType = CsvFileTypes.fromFileName(fileName);
//
//            switch (fileType) {
//                case USER:
//                    CsvProcessingResult userResult = processUserCsv(fileReader);
//                    totalRecords += userResult.getTotalRecords();
//                    successCount += userResult.getSuccessCount();
//                    errors.addAll(userResult.getErrors());
//                    break;
//
//                default:
//                    log.error("Unsupported file type: {}", fileType);
//                    throw new IllegalArgumentException("Unsupported file type: " + fileName);
//            }
//            return generateResultMessage(totalRecords, successCount, errors);
//        } catch (Exception e) {
//            throw new RuntimeException("Error processing CSV file: " + e.getMessage(), e);
//        }
//    }
//
//    private CsvProcessingResult processUserCsv(InputStreamReader fileReader) {
//        CsvToBean<UserCsvDto> csvToBean = new CsvToBeanBuilder<UserCsvDto>(fileReader)
//                .withType(UserCsvDto.class)
//                .build();
//
//        List<UserCsvDto> records = csvToBean.parse();
//        log.info("Parsed CSV data: {}", records.size());
//        List<String> errors = new ArrayList<>();
//        int successCount = 0;
//
//        List<UserCsvDto> validRecords = new ArrayList<>();
//        List<UserCsvDto> invalidRecords = new ArrayList<>();
//
//        for (UserCsvDto record : records) {
//            log.info("Validating record: {}", record);
//            Set<ConstraintViolation<UserCsvDto>> violations = validator.validate(record);
//
//            if (!violations.isEmpty()) {
//                StringBuilder error = new StringBuilder("Error in record: ");
//                violations.forEach(v -> error.append(v.getMessage()).append("; "));
//                errors.add(error.toString());
//                invalidRecords.add(record);
//            } else {
//                validRecords.add(record);
//            }
//        }
//
//        try {
//            if (!validRecords.isEmpty()) {
//                List<User> usersToSave = validRecords.stream()
//                        .map(UserMapper::mapUserCsvDtoToUser)
//                        .collect(Collectors.toList());
//                userRepository.saveAll(usersToSave);
//                successCount = usersToSave.size();
//            }
//        } catch (Exception e) {
//            errors.add("Error saving records: " + e.getMessage());
//        }
//
//        log.info("CSV processing completed. Total Records: {}, Successfully Processed: {}, Errors: {}",
//                records.size(), successCount, errors.size());
//
//        return new CsvProcessingResult(records.size(), successCount, errors);
//    }
//
//    private String generateResultMessage(int totalRecords, int successCount, List<String> errors) {
//        StringBuilder result = new StringBuilder();
//        result.append("Total Records: ").append(totalRecords).append("\n");
//        result.append("Successfully Processed: ").append(successCount).append("\n");
//        result.append("Errors: ").append(errors.size()).append("\n");
//        errors.forEach(error -> result.append("- ").append(error).append("\n"));
//        return result.toString();
//    }
//
//}
