package com.NonSenseGenerator.language;

import com.NonSenseGenerator.model.Gender;

/**
 * @param gender null in languages without grammatical gender
 * @param name   whether this is a name, which has no plural and takes no article
 */
public record Noun(String singular, String plural, Gender gender, boolean name) {

    public Noun(String singular, String plural, Gender gender) {
        this(singular, plural, gender, false);
    }

    public String form(boolean isPlural) {
        return isPlural ? plural : singular;
    }
}
