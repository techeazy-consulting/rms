package com.techeazy.rms.service;


import com.techeazy.rms.model.enumeration.ParticipantField;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;


public interface CSVService {
    List<Map<String, String>>  parseCsv(MultipartFile file);
    List<Map<ParticipantField, String>> parseCampaignCsv(MultipartFile file);
    <T> List<T> parseAndValidateCsv(
            MultipartFile file,
            Class<T> dtoClass,
            List<String> failureMessages
    );
}
