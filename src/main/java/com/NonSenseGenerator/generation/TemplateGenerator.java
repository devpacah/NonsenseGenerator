package com.NonSenseGenerator.generation;

import com.NonSenseGenerator.language.Adjective;
import com.NonSenseGenerator.language.Determiner;
import com.NonSenseGenerator.language.LanguageRules;
import com.NonSenseGenerator.language.Noun;
import com.NonSenseGenerator.model.Gender;
import com.NonSenseGenerator.model.GeneratedSentence;
import com.NonSenseGenerator.model.GeneratedSentence.Segment;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;

/**
 * Fills the placeholders of a template:
 * <ul>
 *   <li>NOUN, NOUNS: singular and plural
 *   <li>VERB, VERBS, VERBP: infinitive, "it jumps", "they jump"
 *   <li>ADJ, or ADJ_MS, ADJ_FS, ADJ_MP, ADJ_FP to agree with a noun written in the template
 *   <li>NOUN_ADJ, NOUNS_ADJ: a noun with an adjective that agrees with it
 *   <li>THE_ or A_ in front of these: the same with an article
 *   <li>ADV, ADP, PLACE
 * </ul>
 */
@Component
public class TemplateGenerator {

    public GeneratedSentence generate(Template template, WordBag words) {
        String content = template.content();
        List<Segment> segments = new ArrayList<>();
        Matcher matcher = Template.PLACEHOLDER.matcher(content);
        int position = 0;

        while (matcher.find()) {
            String word = wordFor(matcher.group(1), words);
            String before = fitLastArticle(content.substring(position, matcher.start()), word, words.rules());
            if (!before.isEmpty()) {
                segments.add(new Segment(before, false));
            }
            segments.add(new Segment(word, true));
            position = matcher.end();
        }
        segments.add(new Segment(content.substring(position), false));
        return new GeneratedSentence(segments);
    }

    /** Turns "... can a " into "... can an " when the next word needs it. */
    private static String fitLastArticle(String text, String nextWord, LanguageRules rules) {
        if (!text.endsWith(" ") || text.isBlank()) {
            return text;
        }
        String trimmed = text.stripTrailing();
        int start = trimmed.lastIndexOf(' ') + 1;
        String last = trimmed.substring(start);
        String fitted = rules.fitArticle(last, nextWord, null);
        return fitted.equals(last) ? text : text.substring(0, start) + fitted + (fitted.endsWith("'") ? "" : " ");
    }

    private static String wordFor(String placeholder, WordBag words) {
        return switch (placeholder) {
            case "NOUN" -> words.noun(false).singular();
            case "NOUNS" -> words.noun(true).plural();
            case "VERB" -> words.verb().infinitive();
            case "VERBS" -> words.verb().singular();
            case "VERBP" -> words.verb().plural();
            case "ADJ", "ADJ_MS" -> words.adjective().masculine();
            case "ADJ_FS" -> words.adjective().feminine();
            case "ADJ_MP" -> words.adjective().masculinePlural();
            case "ADJ_FP" -> words.adjective().femininePlural();
            case "ADV" -> words.adverb();
            case "ADP" -> words.preposition();
            case "PLACE" -> words.place();
            default -> phraseFor(placeholder, words);
        };
    }

    private static String phraseFor(String placeholder, WordBag words) {
        boolean plural = placeholder.contains("NOUNS");
        Noun noun = words.noun(plural);
        List<Adjective> adjectives = placeholder.endsWith("_ADJ") ? List.of(words.adjective()) : List.of();
        if (placeholder.startsWith("THE_")) {
            return words.rules().nounPhrase(Determiner.THE, noun, plural, adjectives);
        }
        if (placeholder.startsWith("A_")) {
            return words.rules().nounPhrase(Determiner.A, noun, plural, adjectives);
        }
        if (placeholder.equals("NOUN_ADJ") || placeholder.equals("NOUNS_ADJ")) {
            Gender gender = noun.gender();
            return noun.form(plural) + " " + adjectives.getFirst().form(gender, plural);
        }
        throw new IllegalStateException("Unknown placeholder: " + placeholder);
    }
}
