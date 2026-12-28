package com.NonSenseGenerator.tagger;

import com.NonSenseGenerator.language.EnglishRules;
import com.NonSenseGenerator.model.Gender;
import com.NonSenseGenerator.model.Language;
import com.NonSenseGenerator.model.Token;
import opennlp.tools.lemmatizer.LemmatizerME;
import opennlp.tools.postag.POSTaggerME;
import opennlp.tools.sentdetect.SentenceDetectorME;
import opennlp.tools.tokenize.TokenizerME;
import opennlp.tools.util.Span;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Finds the part of speech and the base form of every word without any network access, using Apache
 * OpenNLP. The result has the same form and uses the same tags as Google's.
 */
@Component
public class LocalTagger {

    private static final Set<String> FORMS_OF_BE = Set.of(
            "am", "is", "are", "was", "were", "be", "been", "being", "'m", "'s", "'re",
            "è", "sono", "sei", "siamo", "siete", "era", "erano", "sarà", "saranno", "fu", "furono");
    private static final Set<String> NOMINAL = Set.of("NOUN", "PROPN", "PRON");

    private final Map<Language, LanguageModels> models = new EnumMap<>(Language.class);
    private final EnglishRules english = new EnglishRules();

    public LocalTagger() throws IOException {
        for (Language language : Language.values()) {
            models.put(language, LanguageModels.load(language));
        }
    }

    public List<Token> analyze(String text, Language language) {
        LanguageModels model = models.get(language);
        var tokenizer = new TokenizerME(model.tokens());
        var tagger = new POSTaggerME(model.pos());
        var lemmatizer = new LemmatizerME(model.lemmas());
        List<Token> result = new ArrayList<>();

        for (Span sentence : new SentenceDetectorME(model.sentence()).sentPosDetect(text)) {
            String sentenceText = sentence.getCoveredText(text).toString();
            Span[] spans = tokenizer.tokenizePos(sentenceText);
            String[] words = Span.spansToStrings(spans, sentenceText);
            String[] tags = tagger.tag(words);
            for (int i = 0; i < tags.length; i++) {
                tags[i] = cleanTag(words[i], tags[i]);
            }
            recoverMissedVerb(words, tags);
            String[] lemmas = lemmatizer.lemmatize(words, tags);

            List<DependencyGuesser.Link> links = DependencyGuesser.link(List.of(tags));
            int offset = result.size();
            for (int i = 0; i < words.length; i++) {
                String lemma = lemma(words, tags, lemmas, i, language);
                Gender gender = language == Language.ITALIAN && tags[i].equals("NOUN")
                        ? ItalianForms.gender(words, i, lemma) : null;
                result.add(new Token(words[i], lemma, toGoogleTag(tags[i]),
                        offset + links.get(i).head(), links.get(i).label(),
                        tags[i].equals("PROPN"), gender, sentence.getStart() + spans[i].getStart()));
            }
        }
        return result;
    }

    private String lemma(String[] words, String[] tags, String[] lemmas, int i, Language language) {
        String word = words[i].toLowerCase(Locale.ROOT);
        String lemma = lemmas[i].toLowerCase(Locale.ROOT);
        if (language == Language.ENGLISH) {
            return switch (tags[i]) {
                case "AUX" -> isBe(word) ? "be" : lemma;
                case "NOUN" -> english.singular(lemma); // the model misses some, such as "women"
                case "VERB" -> english.infinitive(lemma);
                default -> lemma;
            };
        }
        return switch (tags[i]) {
            case "AUX" -> isBe(word) ? "essere" : lemma;
            case "NOUN" -> ItalianForms.nounLemma(words, i, lemma);
            case "ADJ" -> ItalianForms.adjectiveLemma(word, lemma);
            case "VERB" -> ItalianForms.verbLemma(word, lemma);
            default -> lemma;
        };
    }

    private static String cleanTag(String word, String tag) {
        if (word.chars().noneMatch(Character::isLetter)) {
            return tag.equals("NUM") ? tag : "PUNCT";
        }
        // merged words get a double tag: "don't" is AUX+PART, "della" is ADP+DET
        return tag.split("\\+")[0];
    }

    /**
     * Short sentences sometimes get no verb, because "sleeps" in "The angry cat sleeps" could also be
     * a noun. A sentence needs a verb, so take the last noun that directly follows another noun.
     */
    private static void recoverMissedVerb(String[] words, String[] tags) {
        for (int i = 0; i < tags.length; i++) {
            if (tags[i].equals("VERB") || (tags[i].equals("AUX") && isBe(words[i]))) {
                return;
            }
        }
        for (int i = tags.length - 1; i > 0; i--) {
            if (tags[i].equals("NOUN") && NOMINAL.contains(tags[i - 1])) {
                tags[i] = "VERB";
                return;
            }
        }
    }

    private static boolean isBe(String word) {
        return FORMS_OF_BE.contains(word.toLowerCase(Locale.ROOT));
    }

    private static String toGoogleTag(String tag) {
        return switch (tag) {
            case "PROPN" -> "NOUN";
            case "AUX" -> "VERB";
            case "CCONJ" -> "CONJ";
            case "SCONJ" -> "ADP";
            case "PART" -> "PRT";
            case "INTJ", "SYM" -> "X";
            default -> tag;
        };
    }
}
