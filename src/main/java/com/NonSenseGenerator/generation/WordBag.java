package com.NonSenseGenerator.generation;

import com.NonSenseGenerator.language.Adjective;
import com.NonSenseGenerator.language.LanguageRules;
import com.NonSenseGenerator.language.Noun;
import com.NonSenseGenerator.language.Verb;
import com.NonSenseGenerator.model.Language;
import com.NonSenseGenerator.model.Token;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

/**
 * The words available for one generated sentence: first the user's own words, each used once, then
 * random words from the vocabulary. Create a new bag for every request; it must not be shared.
 */
public class WordBag {

    private final Vocabulary vocabulary;
    private final LanguageRules rules;
    private final List<Noun> nouns = new ArrayList<>();
    private final List<Adjective> adjectives = new ArrayList<>();
    private final List<Verb> verbs = new ArrayList<>();
    private final List<String> adverbs = new ArrayList<>();
    private final List<String> prepositions = new ArrayList<>();

    public WordBag(List<Token> tokens, Vocabulary vocabulary) {
        this.vocabulary = vocabulary;
        this.rules = vocabulary.rules();
        tokens.stream().filter(token -> !rules.isFunctionWord(token)).forEach(this::add);
    }

    private void add(Token token) {
        String word = token.text().toLowerCase(Locale.ROOT);
        switch (token.tag()) {
            case "NOUN" -> nouns.add(token.proper()
                    ? new Noun(token.text(), token.text(), rules.noun(word, token.gender()).gender(), true)
                    : rules.noun(token.lemma(), token.gender()));
            // English comparatives such as "happier" stay as they are; Italian needs the base form to agree
            case "ADJ" -> adjectives.add(rules.adjective(
                    rules.language() == Language.ENGLISH ? word : token.lemma()));
            case "VERB" -> {
                if (!token.label().startsWith("AUX")) { // "is" in "is sleeping" does not mean anything by itself
                    verbs.add(rules.verb(token.lemma()));
                }
            }
            case "ADV" -> adverbs.add(word);
            case "ADP" -> {
                if (rules.isUsablePreposition(word)) {
                    prepositions.add(word);
                }
            }
            default -> {
                // other words are not used
            }
        }
    }

    public LanguageRules rules() {
        return rules;
    }

    /** Never returns a name when a plural is needed. */
    public Noun noun(boolean plural) {
        List<Noun> usable = plural ? nouns.stream().filter(noun -> !noun.name()).toList() : nouns;
        Noun noun = Vocabulary.pick(usable.isEmpty() ? vocabulary.nouns() : usable);
        nouns.remove(noun);
        return noun;
    }

    public Adjective adjective() {
        return take(adjectives, vocabulary.adjectives());
    }

    public Verb verb() {
        return take(verbs, vocabulary.verbs());
    }

    public String adverb() {
        return take(adverbs, vocabulary.adverbs());
    }

    public String preposition() {
        return take(prepositions, vocabulary.prepositions());
    }

    public String place() {
        return Vocabulary.pick(vocabulary.places());
    }

    public String conjunction() {
        return Vocabulary.pick(vocabulary.conjunctions());
    }

    public Vocabulary.People people() {
        return Vocabulary.pick(vocabulary.people());
    }

    private static <T> T take(List<T> userWords, List<T> others) {
        return userWords.isEmpty() ? Vocabulary.pick(others)
                : userWords.remove(ThreadLocalRandom.current().nextInt(userWords.size()));
    }
}
