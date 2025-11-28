package com.techeazy.rms.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GoogleSheetsService {
    private final GoogleSheetsManager googleSheetsManager;
}
