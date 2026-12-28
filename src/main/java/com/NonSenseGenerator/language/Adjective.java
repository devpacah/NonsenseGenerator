package com.NonSenseGenerator.language;

import com.NonSenseGenerator.model.Gender;

public record Adjective(String masculine, String feminine, String masculinePlural, String femininePlural) {

    static Adjective invariable(String word) {
        return new Adjective(word, word, word, word);
    }

    public String form(Gender gender, boolean plural) {
        if (gender == Gender.FEMININE) {
            return plural ? femininePlural : feminine;
        }
        return plural ? masculinePlural : masculine;
    }
}
