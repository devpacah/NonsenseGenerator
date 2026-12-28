package com.NonSenseGenerator.generation;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/** Small spelling rules, good enough for the words in the datasets. */
final class English {

    private static final Map<String, String> IRREGULAR_PLURALS = Map.of(
            "phenomenon", "phenomena", "nucleus", "nuclei", "fauna", "fauna", "flora", "flora");
    private static final Pattern HISSING_END = Pattern.compile(".*(s|x|z|ch|sh)");
    private static final Pattern CONSONANT_Y_END = Pattern.compile(".*[^aeiou]y");
    private static final Pattern VOWEL_SOUND =
            Pattern.compile("(?!(uni([^nm]|$)|us[aeiu]|eu|ut[ei]|ura|one\\b|once\\b|ubiq))[aeiou].*|(hour|honest|honou?r|heir).*");

    private English() {
    }

    static String plural(String noun) {
        String irregular = IRREGULAR_PLURALS.get(noun);
        return irregular != null ? irregular : withS(noun);
    }

    static String thirdPerson(String verb) {
        return withS(verb);
    }

    static boolean takesAn(String nextWord) {
        return VOWEL_SOUND.matcher(nextWord.toLowerCase(Locale.ROOT)).matches();
    }

    static String capitalize(String text) {
        return text.isEmpty() ? text : text.substring(0, 1).toUpperCase(Locale.ROOT) + text.substring(1);
    }

    private static String withS(String word) {
        if (HISSING_END.matcher(word).matches()) {
            return word + "es";
        }
        if (CONSONANT_Y_END.matcher(word).matches()) {
            return word.substring(0, word.length() - 1) + "ies";
        }
        return word + "s";
    }
}
