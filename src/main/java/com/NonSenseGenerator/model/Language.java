package com.NonSenseGenerator.model;

import java.util.Locale;

public enum Language {
    ENGLISH("en"), ITALIAN("it");

    private final String code;

    Language(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }

    /** Italian for Italian locales, English for all others. */
    public static Language of(Locale locale) {
        return ITALIAN.code.equals(locale.getLanguage()) ? ITALIAN : ENGLISH;
    }
}
