package com.NonSenseGenerator.service;

import com.NonSenseGenerator.client.DictionaryClient;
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

        assertThatCode(() -> validator.validate(List.of(token("cat", "NOUN"), token("sits", "VERB"))))
                .doesNotThrowAnyException();
    }

    @Test
    void reportsAllUnknownWordsTogether() {
        assertInvalid("Unknown words: blorf, zib", token("blorf", "NOUN"), token("zib", "VERB"));
    }

    @Test
    void requiresANounAndAVerb() {
        assertInvalid("The sentence must contain a verb", token("cat", "NOUN"));
        assertInvalid("The sentence must contain a noun", token("sits", "VERB"));
        assertInvalid("The sentence must contain at least one noun and one verb", token("red", "ADJ"));
        verify(dictionary, never()).isKnown(anyString());
    }

    @Test
    void doesNotLookUpNamesOrFormsOfToBe() {
        validator.validate(List.of(token("Kitty", "NOUN"), new Token("is", "be", "VERB", 0, "ROOT")));

        verify(dictionary, never()).isKnown(anyString());
    }

    @Test
    void doesNotLookUpContractions() {
        validator.validate(List.of(token("Kitty", "NOUN"), token("don't", "VERB"), token("ca", "VERB")));

        verify(dictionary, never()).isKnown(anyString());
    }

    private void assertInvalid(String message, Token... tokens) {
        assertThatThrownBy(() -> validator.validate(List.of(tokens)))
                .isInstanceOf(UserInputException.class).hasMessage(message);
    }
}
