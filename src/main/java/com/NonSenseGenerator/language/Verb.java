package com.NonSenseGenerator.language;

/**
 * @param singular third person singular, present tense
 * @param plural   third person plural, present tense
 */
public record Verb(String infinitive, String singular, String plural) {

    public String present(boolean isPlural) {
        return isPlural ? plural : singular;
    }
}
