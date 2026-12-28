package com.NonSenseGenerator.generation;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class EnglishTest {

    @ParameterizedTest
    @CsvSource({"orb,orbs", "prophecy,prophecies", "nexus,nexuses", "galaxy,galaxies",
            "phenomenon,phenomena", "fauna,fauna", "alloy,alloys"})
    void plural(String noun, String expected) {
        assertThat(English.plural(noun)).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({"warp,warps", "flux,fluxes", "imbue,imbues", "phase-shift,phase-shifts"})
    void thirdPerson(String verb, String expected) {
        assertThat(English.thirdPerson(verb)).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({"orb,true", "Amazon,true", "hour,true", "umbrella,true", "unusual,true",
            "galaxy,false", "university,false", "useful,false", "one,false", "hull,false"})
    void takesAn(String word, boolean expected) {
        assertThat(English.takesAn(word)).isEqualTo(expected);
    }
}
