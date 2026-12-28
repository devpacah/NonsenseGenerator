package com.NonSenseGenerator.service;

import com.NonSenseGenerator.client.DictionaryClient;
import com.NonSenseGenerator.model.Language;
import com.NonSenseGenerator.model.Token;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.NonSenseGenerator.Tokens.token;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SentenceValidatorTest {

    private final DictionaryClient dictionary = mock();
    private final SentenceValidator validator = new SentenceValidator(dictionary);

    @Test
    void acceptsKnownWords() {
        when(dictionary.isKnown(anyString())).thenReturn(true);

        assertThatCode(() -> validator.validate(List.of(token("cat", "NOUN"), token("sits", "VERB")), Language.ENGLISH))
                .doesNotThrowAnyException();
    }

    @Test
    void reportsAllUnknownWordsTogether() {
        assertThatThrownBy(() -> validator.validate(
                List.of(token("blorf", "NOUN"), token("zib", "VERB")), Language.ENGLISH))
                .isInstanceOfSatisfying(UserInputException.class,
                        e -> org.assertj.core.api.Assertions.assertThat(e.getArguments()).containsExactly("blorf, zib"));
    }

    @Test
    void requiresANounAndAVerb() {
        assertInvalid("error.no-verb", token("cat", "NOUN"));
        assertInvalid("error.no-noun", token("sits", "VERB"));
        assertInvalid("error.no-noun-and-verb", token("red", "ADJ"));
        verify(dictionary, never()).isKnown(anyString());
    }

    @Test
    void doesNotLookUpNamesOrFormsOfToBe() {
        validator.validate(List.of(token("Kitty", "NOUN"), new Token("is", "be", "VERB", 0, "ROOT")), Language.ENGLISH);

        verify(dictionary, never()).isKnown(anyString());
    }

    @Test
    void doesNotLookUpContractions() {
        validator.validate(List.of(token("Kitty", "NOUN"), token("don't", "VERB"), token("ca", "VERB")), Language.ENGLISH);

        verify(dictionary, never()).isKnown(anyString());
    }

    @Test
    void doesNotAskTheEnglishDictionaryAboutItalian() {
        validator.validate(List.of(token("gatto", "NOUN"), token("dorme", "VERB")), Language.ITALIAN);

        verify(dictionary, never()).isKnown(anyString());
    }

    private void assertInvalid(String message, Token... tokens) {
        assertThatThrownBy(() -> validator.validate(List.of(tokens), Language.ENGLISH))
                .isInstanceOf(UserInputException.class).hasMessage(message);
    }
}
