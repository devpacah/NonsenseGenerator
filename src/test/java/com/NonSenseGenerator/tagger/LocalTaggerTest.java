package com.NonSenseGenerator.tagger;

import com.NonSenseGenerator.model.Gender;
import com.NonSenseGenerator.model.Language;
import com.NonSenseGenerator.model.Token;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

class LocalTaggerTest {

    private final LocalTagger tagger = new LocalTagger();

    LocalTaggerTest() throws IOException {
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            The cat sleeps on the warm roof    | DET NOUN VERB ADP DET ADJ NOUN
            The angry cat sleeps               | DET ADJ NOUN VERB
            Mario eats a delicious pizza       | NOUN VERB DET ADJ NOUN
            my dog is very happy               | PRON NOUN VERB ADV ADJ
            Why did the chicken cross the road | ADV VERB DET NOUN VERB DET NOUN
            I don't like cold coffee           | PRON VERB VERB ADJ NOUN
            """)
    void tagsWordsLikeGoogle(String text, String expected) {
        assertThat(tagger.analyze(text, Language.ENGLISH).stream().map(Token::tag).collect(Collectors.joining(" ")))
                .isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            The cat sleeps on the warm roof | The>cat cat>sleeps sleeps>sleeps on>sleeps the>roof warm>roof roof>on
            Mario eats a delicious pizza    | Mario>eats eats>eats a>pizza delicious>pizza pizza>eats
            my dog is very happy            | my>dog dog>is is>is very>happy happy>is
            """)
    void linksWordsToTheirHead(String text, String expected) {
        List<Token> tokens = tagger.analyze(text, Language.ENGLISH);
        assertThat(tokens.stream().map(token -> token.text() + ">" + tokens.get(token.head()).text())
                .collect(Collectors.joining(" "))).isEqualTo(expected);
    }

    @Test
    void givesEverySentenceItsOwnRoot() {
        List<Token> tokens = tagger.analyze("Dogs jumped over the fence. The cat sleeps on the roof.", Language.ENGLISH);

        assertThat(tokens).filteredOn(token -> token.label().equals("ROOT"))
                .extracting(Token::text).containsExactly("jumped", "sleeps");
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            Two dogs chased three mice       | ENGLISH | two dog chase three mouse
            The women were running           | ENGLISH | the woman be run
            He greeted the noisy ducks       | ENGLISH | he greet the noisy duck
            He drank cold milk               | ENGLISH | he drink cold milk
            Le ragazze corrono               | ITALIAN | il ragazza correre
            Le ragazze stanche dormivano     | ITALIAN | il ragazza stanco dormire
            I cani hanno inseguito le torte  | ITALIAN | il cane avere inseguire il torta
            """)
    void findsTheBaseForm(String text, Language language, String expected) {
        assertThat(tagger.analyze(text, language).stream().map(Token::lemma).collect(Collectors.joining(" ")))
                .isEqualTo(expected);
    }

    @Test
    void findsTheGenderOfItalianNouns() {
        List<Token> tokens = tagger.analyze("La vecchia nave porta il problema verso l'isola", Language.ITALIAN);

        assertThat(tokens).filteredOn(token -> token.tag().equals("NOUN")).extracting(Token::text, Token::gender)
                .containsExactly(tuple("nave", Gender.FEMININE), tuple("problema", Gender.MASCULINE),
                        tuple("isola", Gender.FEMININE));
    }

    @Test
    void knowsWhereEveryWordStarts() {
        String text = "  L'amica dorme.\n\nIl gatto  mangia!";

        assertThat(tagger.analyze(text, Language.ITALIAN)).isNotEmpty()
                .allSatisfy(token -> assertThat(text.substring(token.start())).startsWith(token.text()));
    }

    @Test
    void acceptsTextThatIsNotASentence() {
        for (String text : List.of("?!", "42", "<img src=x onerror=alert(1)>", "🎲 🎲", "a")) {
            assertThat(tagger.analyze(text, Language.ENGLISH)).as(text).isNotEmpty();
        }
    }

    @Test
    void theGuessedLinksAlwaysFormATree() {
        List<String> tags = List.of("NOUN", "PROPN", "PRON", "VERB", "AUX", "DET", "ADJ", "ADV", "ADP",
                "NUM", "PART", "CCONJ", "SCONJ", "PUNCT", "X");
        Random random = new Random(1);
        for (int n = 0; n < 20_000; n++) {
            List<String> sentence = Stream.generate(() -> tags.get(random.nextInt(tags.size())))
                    .limit(1 + random.nextInt(12)).toList();
            List<DependencyGuesser.Link> links = DependencyGuesser.link(sentence);

            List<Integer> roots = IntStream.range(0, links.size()).filter(i -> links.get(i).head() == i).boxed().toList();
            assertThat(roots).as("%s", sentence).hasSize(1);
            for (int i = 0; i < links.size(); i++) {
                int current = i;
                for (int step = 0; step < links.size(); step++) {
                    current = links.get(current).head();
                }
                assertThat(current).as("%s", sentence).isEqualTo(roots.getFirst());
            }
        }
    }
}
