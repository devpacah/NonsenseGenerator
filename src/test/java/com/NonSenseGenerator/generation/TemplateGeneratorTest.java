package com.NonSenseGenerator.generation;

import com.NonSenseGenerator.model.GeneratedSentence;
import com.NonSenseGenerator.model.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.io.IOException;
import java.util.List;

import static com.NonSenseGenerator.Tokens.token;
import static org.assertj.core.api.Assertions.assertThat;

class TemplateGeneratorTest {

    private final WordPicker wordPicker = new WordPicker();
    private final TemplateGenerator generator = new TemplateGenerator();

    TemplateGeneratorTest() throws IOException {
    }

    @ParameterizedTest
    @EnumSource(Template.class)
    void fillsEveryPlaceholder(Template template) {
        String text = generator.generate(template, new WordBag(List.of(), wordPicker)).text();

        assertThat(text).doesNotContain("$", "{", "}").endsWith(".");
    }

    @Test
    void usesTheWordsOfTheUserAndHighlightsThem() {
        WordBag words = new WordBag(List.of(token("spaceship", "NOUN"), token("asteroid", "NOUN"),
                token("massive", "ADJ"), token("navigate", "VERB")), wordPicker);

        GeneratedSentence sentence = generator.generate(Template.TEMPLATE_1, words);

        assertThat(sentence.segments()).filteredOn(GeneratedSentence.Segment::highlighted)
                .extracting(GeneratedSentence.Segment::text)
                .contains("spaceship", "asteroid", "massive", "navigate");
        assertThat(sentence.text()).contains("the massive vessel to navigate ");
    }

    @Test
    void writesAnBeforeAVowel() {
        WordBag words = new WordBag(List.of(token("angry", "ADJ")), wordPicker);

        assertThat(generator.generate(Template.TEMPLATE_9, words).text()).contains(" can an angry ");
    }
}
