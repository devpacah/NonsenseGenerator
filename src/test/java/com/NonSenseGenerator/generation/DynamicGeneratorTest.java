package com.NonSenseGenerator.generation;

import com.NonSenseGenerator.model.Token;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static com.NonSenseGenerator.Tokens.token;
import static org.assertj.core.api.Assertions.assertThat;

class DynamicGeneratorTest {

    private static final Set<String> CANNOT_END_A_SENTENCE = Set.of("that", "which", "and", "the", "a", "an",
            "this", "every", "while", "although", "because", "whereas", "until");

    private final WordPicker wordPicker = new WordPicker();
    private final DynamicGenerator generator = new DynamicGenerator();

    DynamicGeneratorTest() throws IOException {
    }

    @Test
    void sentencesAreNeverCutOff() {
        for (int i = 0; i < 5_000; i++) {
            String text = generator.generate(new WordBag(List.of(), wordPicker)).text();

            assertThat(text).matches("[A-Z].*\\.").doesNotContain("_", "  ").doesNotContainPattern("\\ba [aeio]");
            String lastWord = text.substring(text.lastIndexOf(' ') + 1, text.length() - 1);
            assertThat(CANNOT_END_A_SENTENCE).as(text).doesNotContain(lastWord);
        }
    }

    @Test
    void usesTheVerbOfTheUserAsTyped() {
        for (int i = 0; i < 100; i++) {
            WordBag words = new WordBag(List.of(token("jumped", "VERB")), wordPicker);
            assertThat(generator.generate(words).text()).containsOnlyOnce("jumped");
        }
    }

    /** The generator used to keep the words in a field, which mixed up the words of different users. */
    @Test
    void doesNotMixWordsOfConcurrentRequests() throws Exception {
        List<Callable<List<String>>> users = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            List<Token> tokens = Collections.nCopies(5, token("user" + i, "NOUN"));
            users.add(() -> {
                List<String> results = new ArrayList<>();
                for (int n = 0; n < 1_000; n++) {
                    results.add(generator.generate(new WordBag(tokens, wordPicker)).text());
                }
                return results;
            });
        }
        try (var executor = Executors.newFixedThreadPool(8)) {
            List<Future<List<String>>> futures = executor.invokeAll(users);
            for (int i = 0; i < futures.size(); i++) {
                String own = "user" + i;
                assertThat(futures.get(i).get())
                        .allSatisfy(text -> assertThat(text.replace(own, "")).doesNotContain("user"));
            }
        }
    }
}
