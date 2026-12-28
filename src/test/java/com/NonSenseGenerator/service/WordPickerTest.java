package com.NonSenseGenerator.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Fake ResourceLoader per i test. A seconda del nome del file
 * passato al metodo getResource(String), restituisce un ByteArrayResource
 * contenente alcune parole separate da newline.
 */
class FakeResourceLoader implements ResourceLoader {
    @Override
    public Resource getResource(String location) {
        // Il costruttore di WordPicker richiede di caricare questi percorsi:
        // "classpath:static/dataset/nouns.txt", "adjectives.txt", "verbs.txt", ecc.
        // Qui scegliamo di restituire semplicemente 2 parole per ogni file.
        String content;
        if (location.endsWith("/nouns.txt")) {
            content = "cat\ndog";
        } else if (location.endsWith("adjectives.txt")) {
            content = "big\nsmall";
        } else if (location.endsWith("/verbs.txt")) {
            content = "run\njump";
        } else if (location.endsWith("places.txt")) {
            content = "park\nhome";
        } else if (location.endsWith("adverbs.txt")) {
            content = "quickly\nslowly";
        } else if (location.endsWith("adpositions.txt")) {
            content = "in\nout";
        } else if (location.endsWith("conjunctions.txt")) {
            content = "and\nor";
        } else if (location.endsWith("determiners.txt")) {
            content = "the\na";
        } else if (location.endsWith("pronouns.txt")) {
            content = "he\nshe";
        } else {
            // Qualsiasi altro file: restituiamo un contenuto vuoto
            content = "";
        }
        return new ByteArrayResource(content.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    @Override
    public ClassLoader getClassLoader() {
        return getClass().getClassLoader();
    }
}

class WordPickerTest {


    @Autowired
    private WordPicker wordPicker;

    @BeforeEach
    void setUp() throws IOException {
    wordPicker = new WordPicker(new FakeResourceLoader());
    }

    @Test
    void testRandomEntryReturnsKnownNoun() {
        String noun = wordPicker.randomEntry(WordPicker.enumGrammar.NOUN);
        assertTrue(noun.equals("cat") || noun.equals("dog"),
                "randomEntry(NOUN) deve restituire 'cat' oppure 'dog'");
    }

    @Test
    void testRandomEntryReturnsKnownAdjective() {
        String adj = wordPicker.randomEntry(WordPicker.enumGrammar.ADJ);
        assertTrue(adj.equals("big") || adj.equals("small"),
                "randomEntry(ADJ) deve restituire 'big' oppure 'small'");
    }

    @Test
    void testRandomEntryReturnsKnownVerb() {
        String verb = wordPicker.randomEntry(WordPicker.enumGrammar.VERB);
        assertTrue(verb.equals("run") || verb.equals("jump"),
                "randomEntry(VERB) deve restituire 'run' oppure 'jump'");
    }

    @Test
    void testRandomEntryReturnsKnownPlace() {
        String place = wordPicker.randomEntry(WordPicker.enumGrammar.PLACE);
        assertTrue(place.equals("park") || place.equals("home"),
                "randomEntry(PLACE) deve restituire 'park' oppure 'home'");
    }

    @Test
    void testRandomEntryReturnsKnownAdverb() {
        String adv = wordPicker.randomEntry(WordPicker.enumGrammar.ADV);
        assertTrue(adv.equals("quickly") || adv.equals("slowly"),
                "randomEntry(ADV) deve restituire 'quickly' oppure 'slowly'");
    }

    @Test
    void testRandomEntryReturnsKnownAdposition() {
        String adp = wordPicker.randomEntry(WordPicker.enumGrammar.ADP);
        assertTrue(adp.equals("in") || adp.equals("out"),
                "randomEntry(ADP) deve restituire 'in' oppure 'out'");
    }

    @Test
    void testRandomEntryReturnsKnownConjunction() {
        String conj = wordPicker.randomEntry(WordPicker.enumGrammar.CONJ);
        assertTrue(conj.equals("and") || conj.equals("or"),
                "randomEntry(CONJ) deve restituire 'and' oppure 'or'");
    }

    @Test
    void testRandomEntryReturnsKnownDeterminer() {
        String det = wordPicker.randomEntry(WordPicker.enumGrammar.DET);
        assertTrue(det.equals("the") || det.equals("a"),
                "randomEntry(DET) deve restituire 'the' oppure 'a'");
    }

    @Test
    void testRandomEntryReturnsKnownPronoun() {
        String pron = wordPicker.randomEntry(WordPicker.enumGrammar.PRON);
        assertTrue(pron.equals("he") || pron.equals("she"),
                "randomEntry(PRON) deve restituire 'he' oppure 'she'");
    }

    @Test
    void testRandomEntryThrowsWhenListEmpty() throws IOException {
        // Costruiamo un ResourceLoader che restituisce sempre risorse vuote.
        ResourceLoader emptyLoader = new ResourceLoader() {
            @Override
            public Resource getResource(String location) {
                // Contenuto vuoto per ogni file→ lista interna vuota
                return new ByteArrayResource(new byte[0]);
            }
            @Override
            public ClassLoader getClassLoader() {
                return getClass().getClassLoader();
            }
        };

        // Inizializziamo un WordPicker con liste tutte vuote
        WordPicker pickerEmpty = new WordPicker(emptyLoader);

        // randomEntry(enumValue) deve scattare sempre IllegalStateException
        for (WordPicker.enumGrammar g : WordPicker.enumGrammar.values()) {
            assertThrows(IllegalStateException.class, () -> {
                pickerEmpty.randomEntry(g);
            }, "randomEntry(" + g + ") su lista vuota deve lanciare IllegalStateException");
        }
    }
}