package com.NonSenseGenerator.generation;

import com.NonSenseGenerator.model.GeneratedSentence;
import com.NonSenseGenerator.model.PartOfSpeech;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Builds random sentences with a context-free grammar, an idea taken from
 * "Data Science from Scratch" by Joel Grus.
 *
 * <p>Symbols start with an underscore; anything else is written out as it is. Beyond MAX_DEPTH each
 * symbol uses its SHORT_FORM, which never recurses, so sentences always end and are never cut off.
 */
@Component
public class DynamicGenerator {

    static final int MAX_DEPTH = 3;

    private static final List<String> SINGULAR_SUBJECT = List.of(
            "_DET _ADJ _NOUN _PP",
            "_DET _ADJ _ADJ _NOUN",
            "_DET _NOUN _CLAUSE",
            "_DET _NOUN _PP and _PP");
    private static final List<String> PLURAL_SUBJECT = List.of("_PRON", "_PRON _PP");

    private static final Map<String, List<String>> GRAMMAR = Map.of(
            "_S", List.of(
                    "_SUBJ _VP",
                    "_S _CONJ _S",
                    "_SUBJ _VP _CONJ _SUBJ _VP"),
            "_VP", List.of(
                    "_VERB _ADV _PP",
                    "_VERB _OBJ _PP",
                    "_VERB _ADV and _VERB _OBJ",
                    "_VERB _OBJ _ADV _PP"),
            "_OBJ", List.of(
                    "_DET _ADJ _NOUN",
                    "_DET _NOUN _PP",
                    "_DET _NOUN _CLAUSE",
                    "_THEM"),
            "_PP", List.of(
                    "_ADP _PLACE",
                    "_ADP _DET _ADJ _NOUN",
                    "_ADP _THEM"),
            "_CLAUSE", List.of(
                    "that _VP",
                    "which _VP"));

    private static final Map<String, String> SHORT_FORM = Map.of(
            "_S", "_SUBJ _VP",
            "_VP", "_VERB _ADV",
            "_OBJ", "_DET _NOUN",
            "_PP", "_ADP _PLACE",
            "_CLAUSE", "that _VP");

    public GeneratedSentence generate(WordBag words) {
        List<String> output = new ArrayList<>();
        expand("_S", 0, false, words, output);
        fixArticles(output);
        return GeneratedSentence.plain(English.capitalize(String.join(" ", output)) + ".");
    }

    /** @param plural whether the subject that the symbol belongs to is plural */
    private void expand(String symbol, int depth, boolean plural, WordBag words, List<String> output) {
        if (!symbol.startsWith("_")) {
            output.add(symbol);
        } else if (symbol.equals("_SUBJ") || GRAMMAR.containsKey(symbol)) {
            boolean currentPlural = plural;
            for (String part : production(symbol, depth, plural).split(" ")) {
                if (part.equals("_SUBJ")) {
                    // the verbs that follow have to agree with this new subject
                    currentPlural = ThreadLocalRandom.current().nextInt(4) == 0;
                }
                expand(part, depth + 1, currentPlural, words, output);
            }
        } else {
            output.add(word(symbol, plural, words));
        }
    }

    private static String production(String symbol, int depth, boolean plural) {
        boolean tooDeep = depth >= MAX_DEPTH;
        if (symbol.equals("_SUBJ")) {
            if (tooDeep) {
                return plural ? "_PRON" : "_DET _NOUN";
            }
            return pick(plural ? PLURAL_SUBJECT : SINGULAR_SUBJECT);
        }
        return tooDeep ? SHORT_FORM.get(symbol) : pick(GRAMMAR.get(symbol));
    }

    private static String word(String symbol, boolean plural, WordBag words) {
        return switch (symbol) {
            case "_VERB" -> plural
                    ? words.next(PartOfSpeech.VERB)
                    : words.next(PartOfSpeech.VERB, English::thirdPerson);
            case "_THEM" -> switch (words.next(PartOfSpeech.PRON)) {
                case "they" -> "them";
                case "we" -> "us";
                case String other -> other;
            };
            default -> words.next(PartOfSpeech.valueOf(symbol.substring(1)));
        };
    }

    private static void fixArticles(List<String> output) {
        for (int i = 0; i < output.size() - 1; i++) {
            if (output.get(i).equals("a") && English.takesAn(output.get(i + 1))) {
                output.set(i, "an");
            }
        }
    }

    private static String pick(List<String> options) {
        return options.get(ThreadLocalRandom.current().nextInt(options.size()));
    }
}
