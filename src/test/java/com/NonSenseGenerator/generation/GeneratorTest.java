package com.NonSenseGenerator.generation;

import com.NonSenseGenerator.language.EnglishRules;
import com.NonSenseGenerator.language.ItalianRules;
import com.NonSenseGenerator.model.GeneratedSentence;
import com.NonSenseGenerator.model.Language;
import com.NonSenseGenerator.model.Theme;
import com.NonSenseGenerator.model.Token;
import com.NonSenseGenerator.tagger.LocalTagger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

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

class GeneratorTest {

    private static final Set<String> CANNOT_END_A_SENTENCE = Set.of("that", "and", "the", "a", "an", "this", "every",
            "while", "although", "because", "whereas", "until", "che", "e", "il", "la", "un", "una", "ogni", "mentre", "ma");

    private final Dataset dataset = new Dataset(List.of(new EnglishRules(), new ItalianRules()));
    private final LocalTagger tagger = new LocalTagger();
    private final TemplateGenerator templateGenerator = new TemplateGenerator();
    private final DynamicGenerator dynamicGenerator = new DynamicGenerator();

    GeneratorTest() throws IOException {
    }

    private WordBag bag(Language language, Theme theme, Token... tokens) {
        return new WordBag(List.of(tokens), dataset.vocabulary(language, theme));
    }

    private WordBag bagOf(String text, Language language) {
        return new WordBag(tagger.analyze(text, language), dataset.vocabulary(language, Theme.SPACE));
    }

    private String fillTemplate(int id, String text, Language language) {
        return templateGenerator.generate(dataset.templates(language, Theme.SPACE).get(id - 1), bagOf(text, language)).text();
    }

    @ParameterizedTest
    @EnumSource(Language.class)
    void templatesWorkWithEveryTheme(Language language) {
        for (Theme theme : Theme.values()) {
            assertThat(dataset.templates(language, theme)).hasSize(10);
            for (Template template : dataset.templates(language, theme)) {
                assertThat(template.preview()).contains("[").doesNotContain("[]", "$", "_");
                assertThat(templateGenerator.generate(template, bag(language, theme)).text())
                        .doesNotContain("$", "{", "  ").endsWith(".");
            }
        }
    }

    @Test
    void highlightsOnlyTheFilledInWords() {
        GeneratedSentence sentence = templateGenerator.generate(dataset.templates(Language.ENGLISH, Theme.SPACE).getFirst(),
                bag(Language.ENGLISH, Theme.SPACE, token("massive", "ADJ")));

        assertThat(sentence.segments()).contains(new GeneratedSentence.Segment("massive", true),
                new GeneratedSentence.Segment(" vessel to ", false));
    }

    @Test
    void typedWordsTakeTheFormTheSentenceNeeds() {
        assertThat(fillTemplate(1, "Two dogs chased", Language.ENGLISH))
                .contains("dog").doesNotContain("dogs").contains("vessel to chase ");
        assertThat(fillTemplate(3, "The dog chased", Language.ENGLISH)).contains("dogs chase ");
        assertThat(fillTemplate(9, "An angry dog sleeps", Language.ENGLISH)).contains("can an angry ");
        assertThat(fillTemplate(3, "Il cane nero dormiva", Language.ITALIAN)).contains(" dormono ");
    }

    @Test
    void namesAndAuxiliariesAreNotChanged() {
        for (int i = 0; i < 50; i++) {
            assertThat(fillTemplate(3, "Mario can sleep", Language.ENGLISH)).contains("Mario").doesNotContain("Marios", " can");
            assertThat(dynamicGenerator.generate(bagOf("Marco mangia", Language.ITALIAN)).text())
                    .doesNotContainPattern("(?i)\\b(il|un|ogni|quel|questo) Marco");
        }
    }

    @ParameterizedTest
    @EnumSource(Language.class)
    void dynamicSentencesAreNeverCutOff(Language language) {
        for (int i = 0; i < 3_000; i++) {
            Theme theme = Theme.values()[i % 3];
            String text = dynamicGenerator.generate(bag(language, theme)).text();

            assertThat(text).matches("[\\p{Lu}].*\\.").doesNotContain("_", "  ", "' ").doesNotContainPattern("\\ba [aeio]");
            assertThat(CANNOT_END_A_SENTENCE).as(text)
                    .doesNotContain(text.substring(text.lastIndexOf(' ') + 1, text.length() - 1));
        }
    }

    @Test
    void theVerbAgreesWithItsSubject() {
        for (int i = 0; i < 300; i++) {
            String text = dynamicGenerator.generate(bagOf("They sleeps", Language.ENGLISH)).text();
            assertThat(text).doesNotContainPattern("(?i)\\b(they|we) sleeps\\b").containsOnlyOnce("sleep");
        }
    }

    /** The generator used to keep the words in a field, which mixed up the words of different users. */
    @Test
    void doesNotMixWordsOfConcurrentRequests() throws Exception {
        List<Callable<List<String>>> users = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            Token[] tokens = Collections.nCopies(5, token("user" + i, "NOUN")).toArray(Token[]::new);
            users.add(() -> {
                List<String> results = new ArrayList<>();
                for (int n = 0; n < 1_000; n++) {
                    results.add(dynamicGenerator.generate(bag(Language.ENGLISH, Theme.SPACE, tokens)).text());
                }
                return results;
            });
        }
        try (var executor = Executors.newFixedThreadPool(8)) {
            List<Future<List<String>>> futures = executor.invokeAll(users);
            for (int i = 0; i < futures.size(); i++) {
                String own = "(?i)user" + i;
                assertThat(futures.get(i).get())
                        .allSatisfy(text -> assertThat(text.replaceAll(own, "")).doesNotContain("user"));
            }
        }
    }
}
