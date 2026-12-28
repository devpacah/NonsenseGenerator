package com.NonSenseGenerator.generation;

import com.NonSenseGenerator.model.Language;

import java.util.Arrays;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * A sentence with placeholders such as ${NOUN}. {@link TemplateGenerator} explains the placeholders.
 *
 * @param id position in the templates file, starting at 1
 */
public record Template(int id, String content, String preview) {

    static final Pattern PLACEHOLDER = Pattern.compile("\\$\\{([A-Z_]+)}");

    private static final Map<Language, Map<String, String>> NAMES = Map.of(
            Language.ENGLISH, Map.of("NOUN", "noun", "NOUNS", "nouns", "ADJ", "adjective", "VERB", "verb",
                    "VERBS", "verb", "VERBP", "verb", "ADV", "adverb", "ADP", "preposition", "PLACE", "place"),
            Language.ITALIAN, Map.of("NOUN", "nome", "NOUNS", "nomi", "ADJ", "aggettivo", "VERB", "verbo",
                    "VERBS", "verbo", "VERBP", "verbo", "ADV", "avverbio", "ADP", "preposizione", "PLACE", "luogo"));

    static Template of(int id, String content, Language language) {
        // "${THE_NOUN_ADJ}" becomes "[noun + adjective]"
        String preview = PLACEHOLDER.matcher(content).replaceAll(match -> "["
                + Arrays.stream(match.group(1).split("_")).map(NAMES.get(language)::get)
                .filter(name -> name != null).collect(Collectors.joining(" + ")) + "]");
        return new Template(id, content, preview);
    }
}
