package com.NonSenseGenerator.game;

import com.NonSenseGenerator.generation.Dataset;
import com.NonSenseGenerator.language.EnglishRules;
import com.NonSenseGenerator.language.ItalianRules;
import com.NonSenseGenerator.model.Language;
import com.NonSenseGenerator.model.Token;
import com.NonSenseGenerator.service.SyntaxTreeBuilder;
import com.NonSenseGenerator.service.UserInputException;
import com.NonSenseGenerator.tagger.LocalTagger;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WordGameTest {

    private final LocalTagger tagger = new LocalTagger();
    private final WordGame game = new WordGame(tagger,
            new Dataset(List.of(new EnglishRules(), new ItalianRules())), new SyntaxTreeBuilder());

    WordGameTest() throws IOException {
    }

    private int indexOf(String word, String text, Language language) {
        List<Token> tokens = tagger.analyze(text, language);
        return IntStream.range(0, tokens.size()).filter(i -> tokens.get(i).text().equals(word)).findFirst().orElseThrow();
    }

    private String replace(String text, String word, String answer, Language language) {
        return game.solve(text, List.of(indexOf(word, text, language)), List.of(answer), language).filled().text();
    }

    @Test
    void asksForTheKindOfWordThatWasTakenOut() {
        Puzzle puzzle = game.create("Two dogs quickly chased the red ball", 15, Language.ENGLISH);

        assertThat(puzzle.prompts()).extracting(Prompt::description).containsExactly(
                List.of("word.noun", "form.plural"), List.of("word.adverb"), List.of("word.verb", "form.past"),
                List.of("word.adjective"), List.of("word.noun", "form.singular"));
    }

    @Test
    void takesOutOnlyAsManyWordsAsWanted() {
        for (Language language : Language.values()) {
            assertThat(game.createFromRandomStory(4, language).prompts()).hasSize(4);
        }
    }

    @Test
    void keepsEverythingElseAndFitsTheArticle() {
        assertThat(replace("Look!  A dog\nsleeps on a mat.", "dog", "elephant", Language.ENGLISH))
                .isEqualTo("Look!  An elephant\nsleeps on a mat.");
        assertThat(replace("L'amica apre la porta.", "amica", "zebra", Language.ITALIAN)).isEqualTo("La zebra apre la porta.");
        assertThat(replace("Il cane dorme nel giardino.", "giardino", "zaino", Language.ITALIAN))
                .isEqualTo("Il cane dorme nello zaino.");
        assertThat(replace("Il cane dorme nel giardino.", "cane", "orso", Language.ITALIAN))
                .isEqualTo("L'orso dorme nel giardino.");
    }

    @Test
    void replacesARepeatedWordEverywhere() {
        assertThat(replace("The dog sleeps. The dog eats the cake.", "dog", "king", Language.ENGLISH))
                .isEqualTo("The king sleeps. The king eats the cake.");
    }

    @Test
    void showsTheOriginalWithTheReplacedWordsMarked() {
        String text = "The dog sleeps on the mat.";
        Solution solution = game.solve(text, List.of(1), List.of("king"), Language.ENGLISH);

        assertThat(solution.original().text()).isEqualTo(text);
        assertThat(solution.original().segments()).filteredOn(segment -> segment.highlighted())
                .extracting(segment -> segment.text()).containsExactly("dog");
        assertThat(solution.syntaxTree().content()).isEqualTo("sleeps");
    }

    @Test
    void rejectsWhatThePageWouldNeverSend() {
        String text = "The dog sleeps on the mat.";
        assertError("error.game", text, List.of(0), List.of("x"));
        assertError("error.game", text, List.of(99), List.of("x"));
        assertError("error.game", text, List.of(), List.of());
        assertError("error.missing-answers", text, List.of(1), List.of(" "));
        assertError("error.missing-answers", text, List.of(1), List.of());
        assertError("error.long-answer", text, List.of(1), List.of("x".repeat(41)));
        assertError("error.no-text", "", List.of(1), List.of("x"));
        assertThatThrownBy(() -> game.create("?!", 5, Language.ENGLISH)).hasMessage("error.no-blanks");
        assertThatThrownBy(() -> game.create("a".repeat(1501), 5, Language.ENGLISH)).hasMessage("error.too-long");
    }

    private void assertError(String code, String text, List<Integer> chosen, List<String> answers) {
        assertThatThrownBy(() -> game.solve(text, chosen, answers, Language.ENGLISH))
                .isInstanceOf(UserInputException.class).hasMessage(code);
    }
}
