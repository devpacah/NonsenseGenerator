package com.NonSenseGenerator.generation;

import com.NonSenseGenerator.language.Adjective;
import com.NonSenseGenerator.language.Determiner;
import com.NonSenseGenerator.language.Texts;
import com.NonSenseGenerator.model.GeneratedSentence;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;

/**
 * Builds random sentences with a context-free grammar, an idea taken from
 * "Data Science from Scratch" by Joel Grus.
 *
 * <p>The grammar is the same for every language; how a noun phrase is written is up to the
 * {@link com.NonSenseGenerator.language.LanguageRules}. Beyond MAX_DEPTH each symbol uses its
 * SHORT_FORM, which never recurses, so sentences always end and are never cut off.
 */
@Component
public class DynamicGenerator {

    static final int MAX_DEPTH = 3;

    // _NOUN0, _NOUN1 and _NOUN2 are noun phrases with that many adjectives
    private static final List<String> SINGULAR_SUBJECT = List.of(
            "_NOUN1 _PP",
            "_NOUN2",
            "_NOUN0 _CLAUSE",
            "_NOUN0 _PP _AND _PP");
    private static final List<String> PLURAL_SUBJECT = List.of("_THEY", "_THEY _PP");

    private static final Map<String, List<String>> GRAMMAR = Map.of(
            "_S", List.of(
                    "_SUBJ _VP",
                    "_S _CONJ _S",
                    "_SUBJ _VP _CONJ _SUBJ _VP"),
            "_VP", List.of(
                    "_VERB _ADV _PP",
                    "_VERB _OBJ _PP",
                    "_VERB _ADV _AND _VERB _OBJ",
                    "_VERB _OBJ _ADV _PP"),
            "_OBJ", List.of(
                    "_NOUN1",
                    "_NOUN0 _PP",
                    "_NOUN0 _CLAUSE",
                    "_THEM"),
            "_PP", List.of(
                    "_ADP _PLACE",
                    "_ADP _NOUN1",
                    "_ADP _THEM"),
            "_CLAUSE", List.of("_THAT _VP"));

    private static final Map<String, String> SHORT_FORM = Map.of(
            "_S", "_SUBJ _VP",
            "_VP", "_VERB _ADV",
            "_OBJ", "_NOUN0",
            "_PP", "_ADP _PLACE",
            "_CLAUSE", "_THAT _VP");

    public GeneratedSentence generate(WordBag words) {
        List<String> output = new ArrayList<>();
        expand("_S", 0, false, words, output);
        return GeneratedSentence.plain(Texts.capitalize(String.join(" ", output)) + ".");
    }

    /** @param plural whether the subject that the symbol belongs to is plural */
    private void expand(String symbol, int depth, boolean plural, WordBag words, List<String> output) {
        if (!symbol.equals("_SUBJ") && !GRAMMAR.containsKey(symbol)) {
            output.add(write(symbol, plural, words));
            return;
        }
        boolean currentPlural = plural;
        for (String part : production(symbol, depth, plural).split(" ")) {
            if (part.equals("_SUBJ")) {
                // the verbs that follow have to agree with this new subject
                currentPlural = ThreadLocalRandom.current().nextInt(4) == 0;
            }
            // whatever stands in a clause after an object belongs to that object, which is singular
            boolean partPlural = !symbol.equals("_OBJ") && currentPlural;
            expand(part, depth + 1, partPlural, words, output);
        }
    }

    private static String production(String symbol, int depth, boolean plural) {
        boolean tooDeep = depth >= MAX_DEPTH;
        if (symbol.equals("_SUBJ")) {
            if (tooDeep) {
                return plural ? "_THEY" : "_NOUN0";
            }
            return Vocabulary.pick(plural ? PLURAL_SUBJECT : SINGULAR_SUBJECT);
        }
        return tooDeep ? SHORT_FORM.get(symbol) : Vocabulary.pick(GRAMMAR.get(symbol));
    }

    private static String write(String symbol, boolean plural, WordBag words) {
        return switch (symbol) {
            case "_NOUN0" -> nounPhrase(words, 0);
            case "_NOUN1" -> nounPhrase(words, 1);
            case "_NOUN2" -> nounPhrase(words, 2);
            case "_THEY" -> words.people().subject();
            case "_THEM" -> words.people().object();
            case "_VERB" -> words.verb().present(plural);
            case "_ADV" -> words.adverb();
            case "_ADP" -> words.preposition();
            case "_PLACE" -> words.place();
            case "_CONJ" -> words.conjunction();
            case "_AND" -> words.rules().and();
            case "_THAT" -> words.rules().that();
            default -> throw new IllegalStateException("Unknown symbol: " + symbol);
        };
    }

    private static String nounPhrase(WordBag words, int adjectiveCount) {
        List<Adjective> adjectives = IntStream.range(0, adjectiveCount).mapToObj(i -> words.adjective()).toList();
        return words.rules().nounPhrase(Vocabulary.pick(List.of(Determiner.values())), words.noun(false), false, adjectives);
    }
}
