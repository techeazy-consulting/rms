package com.techeazy.rms.model.enumeration;

public enum PassingYear {
    YEAR_2024("2024"),
    YEAR_2023("2023"),
    YEAR_2022("2022"),
    BEFORE_2021("Before 2021");

    private final String displayName;

    PassingYear(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
