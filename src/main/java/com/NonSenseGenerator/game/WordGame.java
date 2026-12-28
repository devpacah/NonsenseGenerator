package com.NonSenseGenerator.game;

import com.NonSenseGenerator.generation.Dataset;
import com.NonSenseGenerator.language.LanguageRules;
import com.NonSenseGenerator.language.Texts;
import com.NonSenseGenerator.model.GeneratedSentence;
import com.NonSenseGenerator.model.GeneratedSentence.Segment;
import com.NonSenseGenerator.model.Language;
import com.NonSenseGenerator.model.Token;
import com.NonSenseGenerator.service.SyntaxTreeBuilder;
import com.NonSenseGenerator.service.UserInputException;
import com.NonSenseGenerator.tagger.LocalTagger;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Takes words out of a text and puts the player's words in. Nothing is stored: the page sends the text
 * back with the answers, and the built-in tagger always gives the same result for the same text.
 */
@Service
public class WordGame {

    public static final int MAX_LENGTH = 1500;
    public static final int MAX_ANSWER_LENGTH = 40;
    public static final int MAX_BLANKS = 15;

    private static final Set<String> TOO_COMMON = Set.of("be", "have", "do", "essere", "avere", "fare");

    private final LocalTagger tagger;
    private final Dataset dataset;
    private final SyntaxTreeBuilder treeBuilder;

    public WordGame(LocalTagger tagger, Dataset dataset, SyntaxTreeBuilder treeBuilder) {
        this.tagger = tagger;
        this.dataset = dataset;
        this.treeBuilder = treeBuilder;
    }

    public Puzzle createFromRandomStory(int blanks, Language language) {
        return create(dataset.randomStory(language), blanks, language);
    }

    public Puzzle create(String text, int blanks, Language language) {
        List<Token> tokens = analyze(text, language);
        List<Integer> chosen = new ArrayList<>(groupByWord(tokens, dataset.rules(language)).keySet());
        if (chosen.isEmpty()) {
            throw new UserInputException("error.no-blanks");
        }
        Collections.shuffle(chosen);
        List<Prompt> prompts = chosen.stream().limit(Math.clamp(blanks, 1, MAX_BLANKS)).sorted()
                .map(index -> prompt(tokens, index, language)).toList();
        return new Puzzle(text, prompts);
    }

    /** Builds the puzzle again from what the page sent back, to show it once more after a mistake. */
    public Puzzle restore(String text, List<Integer> chosen, Language language) {
        List<Token> tokens = analyze(text, language);
        checkChosen(chosen, groupByWord(tokens, dataset.rules(language)));
        return new Puzzle(text, chosen.stream().map(index -> prompt(tokens, index, language)).toList());
    }

    public Solution solve(String text, List<Integer> chosen, List<String> answers, Language language) {
        List<Token> tokens = analyze(text, language);
        LanguageRules rules = dataset.rules(language);
        Map<Integer, List<Integer>> groups = groupByWord(tokens, rules);
        checkChosen(chosen, groups);
        if (answers.size() != chosen.size() || answers.stream().anyMatch(String::isBlank)) {
            throw new UserInputException("error.missing-answers");
        }
        if (answers.stream().anyMatch(answer -> answer.strip().length() > MAX_ANSWER_LENGTH)) {
            throw new UserInputException("error.long-answer", MAX_ANSWER_LENGTH);
        }

        Map<Integer, String> replacements = new HashMap<>();
        for (int i = 0; i < chosen.size(); i++) {
            for (int index : groups.get(chosen.get(i))) {
                String answer = answers.get(i).strip();
                boolean capital = Character.isUpperCase(tokens.get(index).text().charAt(0));
                replacements.put(index, capital ? Texts.capitalize(answer) : answer);
            }
        }
        return new Solution(fill(text, tokens, replacements, rules),
                mark(text, tokens, replacements.keySet()), treeBuilder.build(tokens));
    }

    private List<Token> analyze(String text, Language language) {
        if (text.isBlank()) {
            throw new UserInputException("error.no-text");
        }
        if (text.length() > MAX_LENGTH) {
            throw new UserInputException("error.too-long", MAX_LENGTH);
        }
        return tagger.analyze(text, language);
    }

    private Prompt prompt(List<Token> tokens, int index, Language language) {
        return new Prompt(index, dataset.rules(language).describe(tokens.get(index)));
    }

    private static void checkChosen(List<Integer> chosen, Map<Integer, List<Integer>> groups) {
        if (chosen.isEmpty() || !groups.keySet().containsAll(chosen)) {
            throw new UserInputException("error.game");
        }
    }

    /**
     * Finds the words that can be taken out. A word that appears several times is asked for once, so
     * the other places do not give it away. The key is the index of the first one.
     */
    private static Map<Integer, List<Integer>> groupByWord(List<Token> tokens, LanguageRules rules) {
        Map<String, List<Integer>> byWord = new LinkedHashMap<>();
        for (int i = 0; i < tokens.size(); i++) {
            Token token = tokens.get(i);
            if (canBeBlank(token, rules)) {
                byWord.computeIfAbsent(token.text().toLowerCase(Locale.ROOT), key -> new ArrayList<>()).add(i);
            }
        }
        Map<Integer, List<Integer>> groups = new LinkedHashMap<>();
        byWord.values().forEach(indices -> groups.put(indices.getFirst(), indices));
        return groups;
    }

    private static boolean canBeBlank(Token token, LanguageRules rules) {
        String word = token.text().toLowerCase(Locale.ROOT);
        if (token.proper() || word.length() < 3 || !word.chars().allMatch(c -> Character.isLetter(c) || c == '-')
                || TOO_COMMON.contains(token.lemma()) || rules.isFunctionWord(token)) {
            return false;
        }
        return switch (token.tag()) {
            case "NOUN", "ADJ" -> true;
            case "VERB" -> !token.label().startsWith("AUX");
            case "ADV" -> word.endsWith("ly") || word.endsWith("mente");
            default -> false;
        };
    }

    private static GeneratedSentence fill(String text, List<Token> tokens, Map<Integer, String> replacements,
                                          LanguageRules rules) {
        List<Segment> segments = new ArrayList<>();
        int position = 0;
        for (int i = 0; i < tokens.size(); i++) {
            Token token = tokens.get(i);
            String next = replacements.get(i + 1);
            String article = next == null ? token.text()
                    : rules.fitArticle(token.text(), next, tokens.get(i + 1).gender());
            if (replacements.containsKey(i)) {
                add(segments, text.substring(position, token.start()), false);
                add(segments, replacements.get(i), true);
                position = token.start() + token.text().length();
            } else if (!article.equals(token.text())) {
                add(segments, text.substring(position, token.start()), false);
                add(segments, article + (article.endsWith("'") ? "" : " "), false);
                position = tokens.get(i + 1).start(); // the article decides whether there is a space
            }
        }
        add(segments, text.substring(position), false);
        return new GeneratedSentence(segments);
    }

    private static GeneratedSentence mark(String text, List<Token> tokens, Set<Integer> marked) {
        List<Segment> segments = new ArrayList<>();
        int position = 0;
        for (int index : marked.stream().sorted().toList()) {
            Token token = tokens.get(index);
            add(segments, text.substring(position, token.start()), false);
            add(segments, token.text(), true);
            position = token.start() + token.text().length();
        }
        add(segments, text.substring(position), false);
        return new GeneratedSentence(segments);
    }

    private static void add(List<Segment> segments, String text, boolean highlighted) {
        if (!text.isEmpty()) {
            segments.add(new Segment(text, highlighted));
        }
    }
}
