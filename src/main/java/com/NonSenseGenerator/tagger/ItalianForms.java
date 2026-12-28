package com.NonSenseGenerator.tagger;

import com.NonSenseGenerator.language.ItalianRules;
import com.NonSenseGenerator.model.Gender;

import java.util.Locale;
import java.util.Set;

/**
 * Corrects base forms that the Italian model gets wrong and finds the gender of nouns, both with the
 * help of the article in front of the noun.
 */
final class ItalianForms {

    private static final Set<String> MASCULINE = Set.of("il", "lo", "un", "uno", "i", "gli", "del", "dello", "dei",
            "degli", "al", "allo", "ai", "agli", "nel", "nello", "nei", "negli", "sul", "sullo", "sui", "sugli",
            "dal", "dallo", "dai", "dagli", "questo", "questi", "quel", "quello", "quei", "quegli");
    private static final Set<String> FEMININE = Set.of("la", "una", "un'", "le", "della", "delle", "alla", "alle",
            "nella", "nelle", "sulla", "sulle", "dalla", "dalle", "questa", "queste", "quella", "quelle");
    private static final Set<String> PLURAL = Set.of("i", "gli", "le", "dei", "degli", "delle", "ai", "agli", "alle",
            "nei", "negli", "nelle", "sui", "sugli", "sulle", "dai", "dagli", "dalle", "questi", "queste", "quei",
            "quegli", "quelle", "due", "tre", "quattro", "cinque", "sei", "molti", "molte", "tanti", "tante", "tutti", "tutte");

    private ItalianForms() {
    }

    static Gender gender(String[] words, int i, String lemma) {
        String article = findBefore(words, i, MASCULINE, FEMININE);
        if (article != null) {
            return MASCULINE.contains(article) ? Gender.MASCULINE : Gender.FEMININE;
        }
        return ItalianRules.guessGender(lemma);
    }

    static String nounLemma(String[] words, int i, String lemma) {
        String word = words[i].toLowerCase(Locale.ROOT);
        String article = findBefore(words, i, MASCULINE, FEMININE);
        boolean feminine = article != null && FEMININE.contains(article);
        // "ragazze" comes back as "ragazzo", but the feminine noun is "ragazza"
        if (lemma.endsWith("o") && (word.endsWith("a") || word.endsWith("e")) && (article == null || feminine)
                && word.length() <= lemma.length() + 1 && !lemma.equals("uovo") && !lemma.equals("dito")) {
            return lemma.substring(0, lemma.length() - 1) + "a";
        }
        // an unknown plural comes back unchanged
        if (lemma.equals(word) && findBefore(words, i, PLURAL, Set.of()) != null) {
            String stem = word.substring(0, word.length() - 1);
            if (word.endsWith("che") || word.endsWith("ghe")) {
                return word.substring(0, word.length() - 2) + "a";
            }
            if (word.endsWith("e")) {
                return stem + "a";
            }
            if (word.endsWith("i")) {
                return stem + (feminine ? "e" : "o");
            }
        }
        return lemma;
    }

    static String adjectiveLemma(String word, String lemma) {
        if (lemma.matches(".*issim[aei]")) {
            return lemma.substring(0, lemma.length() - 1) + "o";
        }
        if (lemma.endsWith("che") || lemma.endsWith("ghe")) {
            return lemma.substring(0, lemma.length() - 2) + "o"; // "stanche" is a form of "stanco"
        }
        // an unknown feminine form comes back unchanged
        return lemma.equals(word) && lemma.endsWith("a") && !lemma.matches("rosa|viola|.*ista")
                ? lemma.substring(0, lemma.length() - 1) + "o" : lemma;
    }

    static String verbLemma(String word, String lemma) {
        if (lemma.matches(".*(are|ere|ire|rre|rsi)")) {
            return lemma;
        }
        String[][] endings = {
                {"(avano|ava|ando|ato|ata|ati|ate|arono)", "are"},
                {"(evano|eva|endo|uto|uta|uti|ute|ettero)", "ere"},
                {"(ivano|iva|iscono|isce|ito|ita|iti|ite|irono)", "ire"},
                {"ano", "are"}};
        for (String[] ending : endings) {
            if (word.matches(".{2,}" + ending[0])) {
                return word.replaceFirst(ending[0] + "$", ending[1]);
            }
        }
        return lemma;
    }

    /** Looks at up to two words before the noun, because an adjective can stand in between. */
    private static String findBefore(String[] words, int i, Set<String> first, Set<String> second) {
        for (int k = i - 1; k >= Math.max(0, i - 2); k--) {
            String word = words[k].toLowerCase(Locale.ROOT).replace('’', '\'');
            if (first.contains(word) || second.contains(word)) {
                return word;
            }
        }
        return null;
    }
}
