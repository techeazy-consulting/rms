package com.techeazy.rms.model.enumeration;

public enum ExperienceLevel {
    FRESHER("Fresher"),
    INTERN("Intern"),
    LESS_THAN_1_YEAR("Less than 1 year"),
    MORE_THAN_1_YEAR("More than 1 year");

    private final String displayName;

    ExperienceLevel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
