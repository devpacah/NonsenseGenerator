package com.NonSenseGenerator.language;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class EnglishRulesTest {

    private final EnglishRules rules = new EnglishRules();

    @ParameterizedTest
    @CsvSource({"orb,orbs", "prophecy,prophecies", "nexus,nexuses", "alloy,alloys", "phenomenon,phenomena",
            "mouse,mice", "wolf,wolves", "coffee machine,coffee machines"})
    void plural(String singular, String plural) {
        assertThat(rules.noun(singular, null).plural()).isEqualTo(plural);
    }

    @ParameterizedTest
    @CsvSource({"warp,warps,warp", "flux,fluxes,flux", "carry,carries,carry", "be,is,are", "have,has,have"})
    void present(String infinitive, String singular, String plural) {
        assertThat(rules.verb(infinitive)).isEqualTo(new Verb(infinitive, singular, plural));
    }

    @ParameterizedTest
    @CsvSource({"orb,an", "Amazon,an", "hour,an", "unusual,an", "galaxy,a", "university,a", "useful,a", "one,a"})
    void article(String next, String expected) {
        assertThat(rules.fitArticle("a", next, null)).isEqualTo(expected);
        assertThat(rules.fitArticle("An", next, null)).isEqualToIgnoringCase(expected).startsWith("A");
        assertThat(rules.fitArticle("the", next, null)).isEqualTo("the");
    }

    @Test
    void nounPhrase() {
        Noun cat = rules.noun("cat", null);
        assertThat(rules.nounPhrase(Determiner.A, cat, false, List.of(rules.adjective("angry")))).isEqualTo("an angry cat");
        assertThat(rules.nounPhrase(Determiner.THIS, cat, true, List.of())).isEqualTo("these cats");
    }
}
