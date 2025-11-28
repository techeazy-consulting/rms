package com.techeazy.rms.model.enumeration;

public enum ParticipantField {
    PARTICIPANT_EMAIL("Email Address"),
    NAME("Name"),
    MOBILE("Mobile Number"),
    COLLEGE_NAME("Provide your college name"),
    CAREER_STAGE("What is your experience level"),
    REFERRAL("How did you know about this opportunity"),
    CITY("Your City"),
    STATE("Your State"),
    LINKEDIN_URL("Enter your LinkedIn profile URL") ;

    private final String headerName;

    ParticipantField(String headerName) {
        this.headerName = headerName;
    }

    public String getHeaderName() {
        return headerName;
    }

    // Helper to find enum from CSV header
    public static ParticipantField fromHeader(String header) {
        for (ParticipantField field : values()) {
            if (field.getHeaderName().equalsIgnoreCase(header.trim())) {
                return field;
            }
        }
        return null;
    }
}
