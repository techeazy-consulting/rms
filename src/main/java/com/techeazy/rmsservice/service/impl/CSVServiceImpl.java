//package com.techeazy.rmsservice.service.impl;
//
//import org.springframework.stereotype.Service;
//
//import java.io.BufferedReader;
//import java.io.IOException;
//import java.io.InputStream;
//import java.io.InputStreamReader;
//import java.nio.charset.StandardCharsets;
//import java.util.*;
//import java.util.stream.Collectors;
//
//@Service
//@Slf4j
//@RequiredArgsConstructor
//public class CSVServiceImpl implements CSVService {
//
//    private final Validator validator;
//    private final StudentRepository studentRepository;
//    private final GoogleDriveManager googleDriveManager;
//
////    @Override
////    public List<Map<String, String>> parseCsv(MultipartFile file) {
////        List<Map<String, String>> csvData = new ArrayList<>();
////        try (
////                BufferedReader fileReader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));
////                CSVParser csvParser = new CSVParser(fileReader, CSVFormat.DEFAULT.withFirstRecordAsHeader())
////        ) {
////            // Access the headers
////            List<String> headers = csvParser.getHeaderNames();
////            log.info("Headers::: {} ", headers);
////
////            // Access each record (row)
////            for (CSVRecord csvRecord : csvParser.getRecords()) {
////                Map<String, String> rowData = new HashMap<>();
////
////                // Add each column's data to the row map
////                for (int i = 0; i < headers.size(); i++) {
////                    rowData.put(this.normalizeHeaderName(headers.get(i)), csvRecord.get(i));
////                }
////
////
////                // Add the row map to the list
////                csvData.add(rowData);
////            }
////
////        } catch (Exception e) {
////            e.printStackTrace();
////        }
////
////        log.info("CSV Data ::: {} ", csvData);
////
////        return csvData;
////    }
//
//
//    @Override
//    public List<Map<String, String>> parseCsv(MultipartFile file) {
//        List<Map<String, String>> csvData = new ArrayList<>();
//
//        try (BufferedReader fileReader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));
//             CSVReader csvReader = new CSVReaderBuilder(fileReader).withSkipLines(1).build()) {
//
//            // Read the CSV headers
//            String[] headers = csvReader.readNext();
//
//            // Parse the CSV records (rows)
//            List<String[]> records = csvReader.readAll();
//            for (String[] record : records) {
//                Map<String, String> rowData = new HashMap<>();
//                for (int i = 0; i < headers.length; i++) {
//                    rowData.put(normalizeHeaderName(headers[i]), record[i]);
//                }
//                csvData.add(rowData);
//            }
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return csvData;
//    }
//
//
//    @Override
//    public void parseCSVFileToDb(MultipartFile file) {
//        try {
//
//            if (!file.getOriginalFilename().endsWith(".csv")) {
//                throw new BadRequestException("Invalid file format. Only CSV files are allowed.");
//            }
//
//            InputStream csvInputStream = file.getInputStream();
//
//            this.inputStreamToDb(csvInputStream);
//
//        } catch (BadRequestException e) {
//            log.error("Error in parseCSVFileToDb service ::: {} ", e.getMessage());
//            e.printStackTrace();
//            throw new BadRequestException(e.getMessage());
//        } catch (IOException e) {
//            log.error("Error in parseCSVFileToDb service ::: {} ", e.getMessage());
//            e.printStackTrace();
//            throw new BadRequestException(e.getMessage());
//        } catch (Exception e) {
//            log.error("Error in parseCSVFileToDb service ::: {} ", e.getMessage());
//            e.printStackTrace();
//            throw new GlobalException(e.getMessage());
//        }
//    }
//
//    public String getCsvFileByIdAndParseToDb(String fileId) {
//        try {
//            InputStream csvInputStream = googleDriveManager.getFileById(fileId);
//            this.inputStreamToDb(csvInputStream);
//        } catch (BadRequestException e) {
//            log.error("Error in parseCSVFileToDb service ::: {} ", e.getMessage());
//            e.printStackTrace();
//            throw new BadRequestException(e.getMessage());
//        } catch (Exception e) {
//            log.error("Error in parseCSVFileToDb service ::: {} ", e.getMessage());
//            e.printStackTrace();
//            throw new GlobalException(e.getMessage());
//        }
//
//        return "Success";
//    }
//
//
//    //Only for .csv file
////    private void inputStreamToDb(InputStream csvInputStream) {
////
////        InputStreamReader reader = new InputStreamReader(csvInputStream);
////
////        CsvToBean<Student> csvToBean = new CsvToBeanBuilder<Student>(reader)
////                .withType(Student.class)
////                .withIgnoreLeadingWhiteSpace(true)
////                .build();
////
////        List<Student> students = csvToBean.parse();
////
////        // Print out parsed students for debugging
////        students.forEach(student -> System.out.println("Parsed student: " + student.getName() + ", " + student.getAddress()));
////
////
////        // Validate each student
////        for (Student student : students) {
////            Set<ConstraintViolation<Student>> violations = validator.validate(student);
////            if (!violations.isEmpty()) {
////                throw new IllegalArgumentException("Validation errors: " + violations.stream()
////                        .map(ConstraintViolation::getMessage)
////                        .collect(Collectors.joining(", ")));
////            }
////        }
////        studentRepository.saveAll(students);
////    }
//
//
//    private void inputStreamToDb(InputStream csvInputStream) {
//
//        InputStreamReader reader = new InputStreamReader(csvInputStream);
//
//        CsvToBean<Student> csvToBean = new CsvToBeanBuilder<Student>(reader)
//                .withType(Student.class)
//                .withIgnoreLeadingWhiteSpace(true)
//                .build();
//
//        List<Student> students = csvToBean.parse();
//
//        // Print out parsed students for debugging
//        students.forEach(student -> log.info("Parsed student: " + student.getName() + ", " + student.getAddress()));
//
//        // Prepare lists for new and updated students
//        List<Student> newStudents = new ArrayList<>();
//        List<Student> updatedStudents = new ArrayList<>();
//
//        // Validate and process each student
//        for (Student student : students) {
//            // Validate student data
//            Set<ConstraintViolation<Student>> violations = this.validator.validate(student);
//            if (!violations.isEmpty()) {
//                String errorMessage = "Validation errors for Student : " +
//                        " Name: " + student.getName() + "\n" +
//                        " Address: " + student.getAddress() + "\n" +
//                        " Phone: " + student.getPhone() + "\n" +
//                        ": " +
//                        violations.stream()
//                                .map(ConstraintViolation::getMessage)
//                                .collect(Collectors.joining(", "));
//                throw new IllegalArgumentException(errorMessage);
//            }
//
//            // Normalize phone number
//            String normalizedPhoneNumber = normalizePhoneNumber(student.getPhone());
//            student.setPhone(normalizedPhoneNumber);
//
//            // Check if a student with the same email exists
//            Optional<Student> existingStudent = studentRepository.findByEmail(student.getEmail());
//
//            if (existingStudent.isPresent()) {
//                // Update the existing student record
//                Student studentToUpdate = existingStudent.get();
//                studentToUpdate.setName(student.getName());
//                studentToUpdate.setAddress(student.getAddress());
//                studentToUpdate.setPhone(student.getPhone());
//                updatedStudents.add(studentToUpdate);
//            } else {
//                // Add to the list of new students
//                newStudents.add(student);
//            }
//        }
//
//        log.info("New students: {}", newStudents);
//        log.info("Updated students: {}", updatedStudents);
//
//        // Save new students
//        if (!newStudents.isEmpty()) {
//            studentRepository.saveAll(newStudents);
//        }
//
//        // Update existing students
//        if (!updatedStudents.isEmpty()) {
//            studentRepository.saveAll(updatedStudents);
//        }
//    }
//
//
//    private String normalizePhoneNumber(String phoneNumber) {
//        // Remove all non-digit characters like spaces, hyphens, etc.
//        phoneNumber = phoneNumber.replaceAll("[^0-9]", "");
//
//        // Remove leading zero or '91' if present at the start
//        if (phoneNumber.startsWith("0")) {
//            phoneNumber = phoneNumber.substring(1);
//        } else if (phoneNumber.startsWith("91")) {
//            phoneNumber = phoneNumber.substring(2);
//        }
//
//        // If the phone number is still 10 digits long after removing leading 91 or 0, add +91
//        if (phoneNumber.length() == 10) {
//            return "+91" + phoneNumber;
//        }
//
//        // If the phone number is not 10 digits after processing, return it as invalid.
//        throw new BadRequestException("Invalid phone number format: " + phoneNumber);
//    }
//
//
//    private String normalizeHeaderName(String headerName) {
//        return headerName.toLowerCase().replace(" ", "_");
//    }
//}
//
