package com.NonSenseGenerator.tagger;

import com.NonSenseGenerator.model.Token;
import opennlp.tools.postag.POSModel;
import opennlp.tools.postag.POSTaggerME;
import opennlp.tools.sentdetect.SentenceDetectorME;
import opennlp.tools.sentdetect.SentenceModel;
import opennlp.tools.tokenize.TokenizerME;
import opennlp.tools.tokenize.TokenizerModel;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Finds the part of speech of every word without any network access, using Apache OpenNLP.
 * The result has the same form and uses the same tags as Google's.
 */
@Component
public class LocalTagger {

    private static final String MODEL_FILE = "opennlp-en-ud-ewt-%s-1.4-3.0.1.bin";
    private static final Set<String> FORMS_OF_BE = Set.of(
            "am", "is", "are", "was", "were", "be", "been", "being", "'m", "'s", "'re");

    // The models can be shared between threads, the tools created from them cannot
    private final SentenceModel sentenceModel;
    private final TokenizerModel tokenizerModel;
    private final POSModel posModel;

    public LocalTagger() throws IOException {
        try (InputStream sentence = open("sentence"); InputStream tokens = open("tokens"); InputStream pos = open("pos")) {
            sentenceModel = new SentenceModel(sentence);
            tokenizerModel = new TokenizerModel(tokens);
            posModel = new POSModel(pos);
        }
    }

    private static InputStream open(String model) throws IOException {
        return new ClassPathResource(MODEL_FILE.formatted(model)).getInputStream();
    }

    public List<Token> analyze(String text) {
        var tokenizer = new TokenizerME(tokenizerModel);
        var tagger = new POSTaggerME(posModel);
        List<Token> result = new ArrayList<>();

        for (String sentence : new SentenceDetectorME(sentenceModel).sentDetect(text)) {
            String[] words = tokenizer.tokenize(sentence);
            String[] tags = tagger.tag(words);
            for (int i = 0; i < tags.length; i++) {
                tags[i] = cleanTag(words[i], tags[i]);
            }
            recoverMissedVerb(words, tags);

            List<DependencyGuesser.Link> links = DependencyGuesser.link(List.of(tags));
            int offset = result.size();
            for (int i = 0; i < words.length; i++) {
                result.add(new Token(words[i], isBe(words[i]) ? "be" : words[i].toLowerCase(Locale.ROOT),
                        toGoogleTag(tags[i]), offset + links.get(i).head(), links.get(i).label()));
            }
        }
        return result;
    }

    private static String cleanTag(String word, String tag) {
        if (word.chars().noneMatch(Character::isLetter)) {
            return tag.equals("NUM") ? tag : "PUNCT";
        }
        // a contraction such as "don't" gets a double tag, AUX+PART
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
            if (tags[i].equals("NOUN") && Set.of("NOUN", "PROPN", "PRON").contains(tags[i - 1])) {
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
