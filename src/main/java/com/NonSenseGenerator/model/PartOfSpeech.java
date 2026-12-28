package com.NonSenseGenerator.model;

import java.util.Optional;

/** The word categories used by the generators. Each one has a dataset file. */
public enum PartOfSpeech {
    NOUN("nouns"),
    ADJ("adjectives"),
    VERB("verbs"),
    PLACE("places"),
    ADV("adverbs"),
    ADP("adpositions"),
    CONJ("conjunctions"),
    DET("determiners"),
    PRON("pronouns");

    private final String dataset;

    PartOfSpeech(String dataset) {
        this.dataset = dataset;
    }

    public String dataset() {
        return dataset;
    }

    /**
     * Maps a Google part-of-speech tag to the category it can fill.
     * Only the categories we want to take from the user's sentence are mapped.
     */
    public static Optional<PartOfSpeech> fromUserTag(String tag) {
        return switch (tag) {
            case "NOUN" -> Optional.of(NOUN);
            case "ADJ" -> Optional.of(ADJ);
            case "VERB" -> Optional.of(VERB);
            case "ADV" -> Optional.of(ADV);
            case "ADP" -> Optional.of(ADP);
            default -> Optional.empty();
        };
    }
}
