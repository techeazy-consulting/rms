package com.techeazy.rms.model.enumeration;

import java.util.Arrays;

public enum CsvFileTypes {
    USER("users");

    private final String identifier;

    CsvFileTypes(String identifier) {
        this.identifier = identifier;
    }

    public static CsvFileTypes fromFileName(String fileName) {
        return Arrays.stream(values())
                .filter(type -> fileName.contains(type.identifier))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported file type"));
    }
}
