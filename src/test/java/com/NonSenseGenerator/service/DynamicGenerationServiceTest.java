package com.NonSenseGenerator.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DynamicGenerationServiceTest {

    private DynamicGenerationService service;
    private ObjectNode emptyWords;

    @BeforeEach
    void setUp() throws Exception {
        service = new DynamicGenerationService(new WordPicker(new FakeResourceLoader()));

        // Costruiamo un JsonNode vuoto per i test
        emptyWords = new ObjectMapper().createObjectNode();

        // Iniettiamo una grammatica di default per non dipendere da initializeDefaultGrammar()
        // Utilizziamo reflection per sovrascrivere il campo privato "grammar"
        Field grammarField = DynamicGenerationService.class.getDeclaredField("grammar");
        grammarField.setAccessible(true);
        // Di default, la grammatica può restare vuota: nessuna espansione di non-terminali
        grammarField.set(service, Collections.<String, List<String>>emptyMap());
    }

    @Test
    void generateSentence_nullWords_throws() {
        assertThrows(IllegalArgumentException.class, () -> {
            service.generateSentence(null);
        });
    }

    @Test
    void generateSentence_simpleTerminalGrammar_returnsSymbol() throws Exception {
        // Preparo grammatica _S -> "HELLO"
        Map<String, List<String>> simpleGrammar = Map.of("_S", List.of("HELLO"));
        injectGrammar(simpleGrammar);

        // Anche senza parole (emptyWords), HELLO sarà trattato come terminale
        String result = service.generateSentence(emptyWords);
        assertEquals("HELLO", result, "Con grammatica semplice _S→HELLO devo ottenere 'HELLO'");
    }

    @Test
    void generateSentence_recursiveGrammar_honorsMaxDepth() throws Exception {
        // Preparo grammatica ricorsiva _S -> "_S"
        Map<String, List<String>> recGrammar = Map.of("_S", List.of("_S"));
        injectGrammar(recGrammar);

        // Con massimo depth = 4, l'espansione deve fermarsi e restituire stringa vuota
        String result = service.generateSentence(emptyWords);
        assertTrue(result.isEmpty(), "Con grammatica ricorsiva e MAX_DEPTH il risultato deve essere vuoto");
    }

    @Test
    void generateSentence_usesWordArray_thenRemovesItem() throws Exception {
        // Preparo grammatica _S -> "_X"
        Map<String, List<String>> grammar1 = Map.of("_S", List.of("_X"));
        injectGrammar(grammar1);

        // Preparo JsonNode words con array X: ["foo","bar"]
        ObjectNode words = new ObjectMapper().createObjectNode();
        words.putArray("X").add("foo").add("bar");

        // Prima chiamata: prende un elemento (foo o bar), ma non può riprendere lo stesso
        String first = service.generateSentence(words);
        // rimuove l'elemento usato; l'array words ora contiene un solo elemento
        assertEquals(1, words.withArray("X").size(), "Dopo una espansione, l'array X deve aver perso un elemento");

        // Seconda chiamata: usa l'altro elemento
        String second = service.generateSentence(words);
        assertEquals(0, words.withArray("X").size(), "Dopo due espansioni, l'array X deve essere vuoto");

        // Il risultato restituito deve essere uno spazio-trimmed del simbolo X, quindi 'foo' o 'bar'
        assertTrue(first.equals("foo") || first.equals("bar"));
        assertTrue(second.equals("foo") || second.equals("bar"));
        assertNotEquals(first, second, "I due valori devono essere distinti in genere");
    }

    // Helper per iniettare la grammatica
    @SuppressWarnings("unchecked")
    private void injectGrammar(Map<String, List<String>> grammarMap) throws Exception {
        Field grammarField = DynamicGenerationService.class.getDeclaredField("grammar");
        grammarField.setAccessible(true);
        grammarField.set(service, grammarMap);
    }
}
