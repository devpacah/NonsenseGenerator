package com.NonSenseGenerator.generation;

import com.NonSenseGenerator.model.PartOfSpeech;
import com.NonSenseGenerator.model.Token;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.UnaryOperator;

/**
 * The words available for one generated sentence: first the user's own words, each used once, then
 * random words from the datasets. Create a new bag for every request; it must not be shared.
 */
public class WordBag {

    private final Map<PartOfSpeech, List<String>> userWords = new EnumMap<>(PartOfSpeech.class);
    private final WordPicker wordPicker;

    public WordBag(List<Token> tokens, WordPicker wordPicker) {
        this.wordPicker = wordPicker;
        for (Token token : tokens) {
            PartOfSpeech.fromUserTag(token.tag()).ifPresent(pos ->
                    userWords.computeIfAbsent(pos, key -> new ArrayList<>()).add(token.text()));
        }
    }

    public String next(PartOfSpeech pos) {
        return next(pos, UnaryOperator.identity());
    }

    /** Applies the inflection to dataset words only. The user's words are kept as they were typed. */
    public String next(PartOfSpeech pos, UnaryOperator<String> inflection) {
        List<String> available = userWords.getOrDefault(pos, List.of());
        if (available.isEmpty()) {
            return inflection.apply(wordPicker.randomWord(pos));
        }
        return available.remove(ThreadLocalRandom.current().nextInt(available.size()));
    }
}
