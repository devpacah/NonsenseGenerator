package com.NonSenseGenerator.service;

import com.NonSenseGenerator.client.DictionaryClient;
import com.NonSenseGenerator.model.Language;
import com.NonSenseGenerator.model.Token;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;

/** Checks that the user's sentence has a noun, a verb and no made-up words. */
@Component
public class SentenceValidator {

    private final DictionaryClient dictionary;

    public SentenceValidator(DictionaryClient dictionary) {
        this.dictionary = dictionary;
    }

    public void validate(List<Token> tokens, Language language) {
        boolean hasNoun = tokens.stream().anyMatch(token -> token.tag().equals("NOUN"));
        boolean hasVerb = tokens.stream().anyMatch(token -> token.tag().equals("VERB"));
        if (!hasNoun && !hasVerb) {
            throw new UserInputException("error.no-noun-and-verb");
        }
        if (!hasNoun) {
            throw new UserInputException("error.no-noun");
        }
        if (!hasVerb) {
            throw new UserInputException("error.no-verb");
        }

        if (language != Language.ENGLISH) {
            return; // the dictionary only knows English
        }
        List<String> unknown = findUnknownWords(tokens.stream()
                .filter(SentenceValidator::needsLookup).map(Token::text).distinct().toList());
        if (!unknown.isEmpty()) {
            throw new UserInputException("error.unknown-words", String.join(", ", unknown));
        }
    }

    // Capitalized words are skipped because they are probably names. Contractions such as "don't" are
    // not in the dictionary, and Google splits "can't" into "ca" and "n't".
    private static boolean needsLookup(Token token) {
        return (token.tag().equals("NOUN") || token.tag().equals("VERB"))
                && !token.lemma().equals("be")
                && !token.text().matches(".*['\u2019].*|ca|wo|sha")
                && !token.text().isEmpty()
                && Character.isLowerCase(token.text().charAt(0));
    }

    /** Looks all words up at the same time, so the wait is one lookup long and not one per word. */
    private List<String> findUnknownWords(List<String> words) {
        Map<String, CompletableFuture<Boolean>> lookups = new LinkedHashMap<>();
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (String word : words) {
                lookups.put(word, CompletableFuture.supplyAsync(() -> dictionary.isKnown(word), executor));
            }
        }
        List<String> unknown = new ArrayList<>();
        lookups.forEach((word, known) -> {
            if (!known.join()) {
                unknown.add(word);
            }
        });
        return unknown;
    }
}
