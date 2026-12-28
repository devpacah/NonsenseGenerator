package com.NonSenseGenerator.language;

import java.util.Locale;

public final class Texts {

    private Texts() {
    }

    public static String capitalize(String text) {
        return text.isEmpty() ? text : text.substring(0, 1).toUpperCase(Locale.ROOT) + text.substring(1);
    }

    /** Puts a space between the words, except after an apostrophe as in "l'isola". */
    static String join(String first, String second) {
        return first.endsWith("'") ? first + second : first + " " + second;
    }
}
