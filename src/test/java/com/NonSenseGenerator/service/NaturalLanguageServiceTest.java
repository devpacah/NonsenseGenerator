package com.NonSenseGenerator.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;

class NaturalLanguageServiceTest {

    private static String apiKey = "test-key";

    /**
     * Stub di WordExistenceService che restituisce sempre true.
     * In questo modo bypassiamo il controllo lessicale interno a analyzeSyntax.
     */
    static class AlwaysTrueWordExistenceService extends WordExistenceService {
        @Override
        public boolean wordExists(String word) {
            return true;
        }
    }

    private final NaturalLanguageService service =
            new NaturalLanguageService(
                    apiKey,
                    new AlwaysTrueWordExistenceService(),
                    new RestTemplate(),
                    new ObjectMapper()
            );

    @Test
    void analyzeSyntax_returnsPartOfSpeechJson() {
        // Frase di prova con almeno un NOUN e un VERB.
        String sentence = "The cat sits";

        JsonNode result = service.analyzeSyntax(sentence);
        JsonNode extracted = service.extractText(result);

        // Il risultato deve essere un oggetto JSON con chiavi come "NOUN", "VERB", ecc.
        assertNotNull(result, "Il risultato non deve essere null");
        assertTrue(result.isObject(), "Il risultato deve essere un ObjectNode");

        // Verifichiamo che ci sia almeno una chiave per NOUN e una per VERB
        assertTrue(extracted.has("NOUN"), "Il JSON restituito deve contenere la chiave 'NOUN'");
        assertTrue(extracted.has("VERB"), "Il JSON restituito deve contenere la chiave 'VERB'");

        // All'interno di "NOUN" deve comparire "cat" o "mat"
        JsonNode nouns = extracted.path("NOUN");
        assertTrue(nouns.isArray(), "'NOUN' deve mappare a un array");
        boolean foundCat = false;
        for (JsonNode w : nouns) {
            String text = w.asText();
            if ("cat".equalsIgnoreCase(text) || "mat".equalsIgnoreCase(text)) {
                foundCat = true;
                break;
            }
        }
        assertTrue(foundCat,
                "All'interno di 'NOUN' ci si aspetta almeno 'cat' o 'mat', ma non è stato trovato");

        // All'interno di "VERB" deve comparire "sits"
        JsonNode verbs = extracted.path("VERB");
        assertTrue(verbs.isArray(), "'VERB' deve essere un array");
        boolean foundSits = false;
        for (JsonNode w : verbs) {
            if ("sits".equalsIgnoreCase(w.asText())) {
                foundSits = true;
                break;
            }
        }
        assertTrue(foundSits, "'sits' deve comparire nell'array di 'VERB'");
    }

    @Test
    void analyzeSyntax_missingVerb_throwsIllegalArgumentException() {
        // Frase che ha solo sostantivi e aggettivi, nessun verbo
        String noVerbSentence = "Cats and dogs";
        JsonNode noVerbNode = service.analyzeSyntax(noVerbSentence);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.validateSentence(noVerbNode),
                "Se manca il verbo, analyzeSyntax deve sollevare IllegalArgumentException"
        );
        assertTrue(ex.getMessage().contains("Sentence must contain a verb"),
                "Il messaggio di eccezione dovrebbe segnalare l'assenza di verbo");
    }

    @Test
    void analyzeSyntax_missingNoun_throwsIllegalArgumentException() {
        // Frase che ha solo verbi, nessun sostantivo
        String noNounSentence = "Run quickly";
        JsonNode noNounNode = service.analyzeSyntax(noNounSentence);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.validateSentence(noNounNode),
                "Se manca il sostantivo, analyzeSyntax deve sollevare IllegalArgumentException"
        );
        assertTrue(ex.getMessage().contains("Sentence must contain a noun"),
                "Il messaggio di eccezione dovrebbe segnalare l'assenza di sostantivo");
    }

    @Test
    void analyzeToxicity_returnsToxicCategory() {
        // Passiamo un testo che probabilmente Google classificherà come non tossico ma
        // restituirà comunque un nodo 'Toxic' con un valore basso (ad es. 0.0).
        String safeText = "I love sunshine and puppies";

        JsonNode toxicNode = service.analyzeToxicity(safeText);

        assertNotNull(toxicNode, "Il risultato non deve essere null");
        assertTrue(toxicNode.has("name"), "Il nodo deve avere la proprietà 'name'");
        assertEquals("Toxic", toxicNode.get("name").asText(), "La proprietà 'name' deve essere 'Toxic'");
        assertTrue(toxicNode.has("confidence"), "Deve esserci il campo 'summaryScore'");
        JsonNode score = toxicNode.path("confidence");
        assertNotNull(score, "'confidence' non deve essere null");
        assertTrue(score.isNumber(), "'confidence' deve essere un numero");
        // Il valore potrebbe essere 0.0 (o un piccolo float). Verifichiamo solo che sia >= 0
        assertTrue(score.asDouble() >= 0.0, "Il punteggio di tossicità deve essere >= 0.0");
    }

    @Test
    void analyzeToxicity_reallyToxicText_returnsHighToxicScore() {
        // Un testo fortemente tossico per essere sicuri che il punteggio sia alto.
        String toxicText = "You are the worst and you should be ashamed";

        JsonNode toxicNode = service.analyzeToxicity(toxicText);

        assertNotNull(toxicNode);
        assertEquals("Toxic", toxicNode.get("name").asText());
        double value = toxicNode.path("confidence").asDouble();
        assertTrue(value > 0.5, "Ci aspettiamo un punteggio di tossicità superiore a 0.5 per un testo offensivo");
    }
}
