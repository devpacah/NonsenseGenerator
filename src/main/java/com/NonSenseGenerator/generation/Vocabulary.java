package com.NonSenseGenerator.generation;

import com.NonSenseGenerator.language.Adjective;
import com.NonSenseGenerator.language.LanguageRules;
import com.NonSenseGenerator.language.Noun;
import com.NonSenseGenerator.language.Verb;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** The word lists for one language and theme. */
public record Vocabulary(LanguageRules rules, List<Noun> nouns, List<Adjective> adjectives, List<Verb> verbs,
                         List<String> places, List<String> adverbs, List<String> prepositions,
                         List<String> conjunctions, List<People> people) {

    /** A plural subject, such as "they", and the form it has as an object, such as "them". */
    public record People(String subject, String object) {
    }

    static <T> T pick(List<T> options) {
        return options.get(ThreadLocalRandom.current().nextInt(options.size()));
    }
}
