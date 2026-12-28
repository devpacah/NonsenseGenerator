package com.NonSenseGenerator.tagger;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.IntPredicate;

/**
 * Guesses how the words of one sentence depend on each other from their tags alone. This is not a
 * parser: it gets common short sentences right and always returns a valid tree.
 */
final class DependencyGuesser {

    private static final Set<String> NOMINAL = Set.of("NOUN", "PROPN", "PRON");
    private static final Set<String> BEFORE_NOUN = Set.of("DET", "ADJ", "ADV", "NUM", "NOUN", "PROPN");

    /** @param head index of the word this one depends on; the root points to itself */
    record Link(int head, String label) {
    }

    private final List<String> tags;
    private final int root;

    private DependencyGuesser(List<String> tags) {
        this.tags = tags;
        this.root = findRoot();
    }

    static List<Link> link(List<String> tags) {
        if (tags.isEmpty()) {
            return List.of();
        }
        var guesser = new DependencyGuesser(tags);
        List<Link> links = new ArrayList<>();
        for (int i = 0; i < tags.size(); i++) {
            links.add(guesser.linkFor(i));
        }
        for (int i = 0; i < links.size(); i++) {
            if (!reachesRoot(i, links, guesser.root)) {
                links.set(i, new Link(guesser.root, "DEP"));
            }
        }
        return links;
    }

    private int findRoot() {
        for (Set<String> candidates : List.of(Set.of("VERB"), Set.of("AUX"), NOMINAL)) {
            int index = next(0, i -> candidates.contains(tags.get(i)));
            if (index >= 0) {
                return index;
            }
        }
        return 0;
    }

    private Link linkFor(int i) {
        if (i == root) {
            return new Link(i, "ROOT");
        }
        return switch (tags.get(i)) {
            case "DET" -> toNoun(i, "DET");
            case "NUM" -> toNoun(i, "NUM");
            case "ADJ" -> {
                if (nounAfter(i) >= 0) {
                    yield toNoun(i, "AMOD");
                }
                // in Italian most adjectives follow their noun
                yield i > 0 && (tags.get(i - 1).equals("NOUN") || tags.get(i - 1).equals("PROPN"))
                        ? new Link(i - 1, "AMOD") : new Link(nearestVerb(i), "ACOMP");
            }
            case "NOUN", "PROPN", "PRON" -> linkNominal(i);
            case "ADV" -> i + 1 < tags.size() && tags.get(i + 1).equals("ADJ")
                    ? new Link(i + 1, "ADVMOD") : new Link(nearestVerb(i), "ADVMOD");
            case "ADP" -> {
                int previous = previous(i - 1, k -> NOMINAL.contains(tags.get(k)) || tags.get(k).equals("VERB"));
                yield new Link(previous >= 0 ? previous : root, "PREP");
            }
            case "AUX", "PART" -> {
                int verb = next(i + 1, k -> tags.get(k).equals("VERB"));
                yield new Link(verb >= 0 ? verb : root, tags.get(i).equals("AUX") ? "AUX" : "PRT");
            }
            case "VERB" -> new Link(root, "CONJ");
            case "CCONJ" -> new Link(root, "CC");
            case "PUNCT" -> new Link(root, "P");
            default -> new Link(root, "DEP");
        };
    }

    private Link linkNominal(int i) {
        int noun = nounAfter(i);
        boolean possessive = tags.get(i).equals("PRON");
        if (noun >= 0) {
            return new Link(noun, possessive ? "POSS" : "NN");
        }
        // walk back over the words that belong to this noun to see what introduces it
        int before = previous(i - 1, k -> !BEFORE_NOUN.contains(tags.get(k)) && !tags.get(k).equals("PRON"));
        if (before >= 0 && tags.get(before).equals("ADP")) {
            return new Link(before, "POBJ");
        }
        int verb = next(i + 1, k -> tags.get(k).equals("VERB"));
        if (before >= 0 && tags.get(before).equals("VERB")) {
            return new Link(before, "DOBJ");
        }
        return verb >= 0 ? new Link(verb, "NSUBJ") : new Link(root, i < root ? "NSUBJ" : "DOBJ");
    }

    private Link toNoun(int i, String label) {
        int noun = nounAfter(i);
        return new Link(noun >= 0 ? noun : root, label);
    }

    /** The noun that ends the noun phrase the word is part of, or -1. */
    private int nounAfter(int i) {
        int noun = -1;
        for (int k = i + 1; k < tags.size() && BEFORE_NOUN.contains(tags.get(k)); k++) {
            boolean isNoun = tags.get(k).equals("NOUN") || tags.get(k).equals("PROPN");
            if (noun >= 0 && !isNoun || tags.get(k).equals("DET")) {
                break;
            }
            if (isNoun) {
                noun = k;
            }
        }
        return noun;
    }

    private int nearestVerb(int i) {
        for (int distance = 1; distance < tags.size(); distance++) {
            for (int k : new int[]{i - distance, i + distance}) {
                if (k >= 0 && k < tags.size() && tags.get(k).equals("VERB")) {
                    return k;
                }
            }
        }
        return root;
    }

    private int next(int from, IntPredicate condition) {
        for (int i = from; i < tags.size(); i++) {
            if (condition.test(i)) {
                return i;
            }
        }
        return -1;
    }

    private static int previous(int from, IntPredicate condition) {
        for (int i = from; i >= 0; i--) {
            if (condition.test(i)) {
                return i;
            }
        }
        return -1;
    }

    private static boolean reachesRoot(int start, List<Link> links, int root) {
        int current = start;
        for (int steps = 0; steps < links.size(); steps++) {
            if (current == root) {
                return true;
            }
            current = links.get(current).head();
        }
        return current == root;
    }
}
