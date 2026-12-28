package com.NonSenseGenerator.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

// This service generates random sentences using a context-free grammar
// This method was inspired by "Data Science from Scratch: First Principles with Python - Joel Grus"
@Service
public class DynamicGenerationService {
    private static final Logger logger = LoggerFactory.getLogger(DynamicGenerationService.class);
    private static final int MAX_DEPTH = 4;  // prevent infinite recursion
    private static final String START_SYMBOL = "_S";  // start with a sentence

    // This is our grammar rules storage
    // Each non-terminal symbol maps to a list of possible expansions
    private final Map<String, List<String>> grammar;
    private final WordPicker wordPicker;
    private JsonNode words;  // words extracted from the input text

    // Enum for grammar symbols
    // These are the non-terminal symbols in our grammar
    private enum GrammarSymbol {
        _S, _NP, _VP, _PP, _CLAUSE
    }

    // Constructor with dependency injection
    @Autowired
    public DynamicGenerationService(WordPicker wordPicker) {
        this.wordPicker = wordPicker;
        this.grammar = new HashMap<>();  // initialize the grammar map
    }

    @PostConstruct // this runs after the constructor but before the service is used
    //The annotation specification dictates that the annotated method
    // MUST run before the service being injected into context or translated into a service.
    private void initializeDefaultGrammar() {
        // Define sentence structures
        // Each rule is like "this can be replaced with one of these options"
        grammar.put("_S", Arrays.asList(
                "_NP _VP",  // simple sentence: noun phrase + verb phrase
                "_S _CONJ _S",  // compound sentence
                "_NP _VP _ADV _CONJ _NP _VP",  // complex sentence with adverb
                "_DET _NOUN _VP _PP _CONJ _PP"  // another complex structure
        ));

        // Define noun phrase structures
        // NP = determiner + adjective + noun + optional prepositional phrase
        grammar.put("_NP", Arrays.asList(
                "_DET _ADJ _NOUN _PP",  // the big dog in the yard
                "_DET _ADJ _ADJ _NOUN",  // the big red ball
                "_PRON _PP",  // him in the corner
                "_DET _NOUN _CLAUSE",  // the man who ran
                "_DET _NOUN _PP _CONJ _PP"  // the book on the shelf and under the lamp
        ));

        // Define verb phrase structures
        // VP = verb + optional adverb + optional prepositional phrase
        grammar.put("_VP", Arrays.asList(
                "_VERB _ADV _PP",  // runs quickly to the store
                "_VERB _NP _PP",  // gives the ball to the dog
                "_VERB _ADJ _PP",  // feels happy about the news
                "_VERB _ADV _CONJ _VERB _NP",  // runs quickly and catches the ball
                "_VERB _NP _ADV _PP"  // throws the ball quickly to the dog
        ));

        // Define prepositional phrase structures
        // PP = preposition + noun phrase
        grammar.put("_PP", Arrays.asList(
                "_ADP _DET _PLACE",  // in the park
                "_ADP _DET _ADJ _NOUN",  // with the red ball
                "_ADP _PRON",  // with him
                "_ADP _DET _NOUN _CLAUSE"  // in the house that Jack built
        ));

        // Define relative clause structures
        // CLAUSE = relative pronoun + verb phrase
        grammar.put("_CLAUSE", Arrays.asList(
                "that _VP",  // that runs
                "who _VP",  // who sings
                "which _VP _PP",  // which sits on the shelf
                "where _NP _VP"  // where the wild things are
        ));
    }

    // Try to generate a word for a given part of speech
    // First check if we have one from the input text, otherwise use WordPicker
    private String generateWord(String symbol) {
        try {
            JsonNode wordArray = words.get(symbol);
            if (wordArray != null && !wordArray.isEmpty()) {
                return handleWordArray(wordArray);
            }
            return generateFromWordPicker(symbol);
        } catch (Exception e) {
            // Something went wrong - log it and return null
            logger.error("Error generating word for symbol {}: {}", symbol, e.getMessage());
            return null;
        }
    }

    // Pick a random word from the array and remove it so we don't use it again
    // This prevents repetition in the generated text
    private String handleWordArray(JsonNode wordArray) {
        int index = ThreadLocalRandom.current().nextInt(wordArray.size());
        String replacement = wordArray.get(index).asText();
        removeWordFromArray(wordArray, replacement);
        return replacement;
    }

    // Remove a word from the array after we've used it
    // This is tricky because JsonNode is immutable, but we can use the iterator
    private void removeWordFromArray(JsonNode wordArray, String word) {
        Iterator<JsonNode> it = wordArray.elements();
        while (it.hasNext()) {
            if (word.equals(it.next().asText())) {
                it.remove();
                break;
            }
        }
    }

    // If we don't have a word from the input text, get one from WordPicker
    // This ensures we always have words to use
    private String generateFromWordPicker(String symbol) {
        try {
            WordPicker.enumGrammar varType = WordPicker.enumGrammar.valueOf(symbol);
            return wordPicker.randomEntry(varType);
        } catch (IllegalArgumentException e) {
            // Not a valid part of speech - log and return null
            logger.debug("No enum constant found for symbol: {}", symbol);
            return null;
        }
    }


    public String generateSentence(JsonNode words) {
        if (words == null) {
            throw new IllegalArgumentException("Words cannot be null");
        }
        this.words = words;
        return expandSymbol(START_SYMBOL, 0).trim();  // start with _S and expand
    }

    private String expandSymbol(String symbol, int depth) {
        // Prevent infinite recursion
        if (depth > MAX_DEPTH) {
            return "";
        }

        // If it's a non-terminal symbol, expand it using grammar rules
        List<String> productions = grammar.get(symbol);
        if (productions != null) {
            return expandProduction(productions, depth);
        }

        // If it's a terminal symbol (part of speech), generate a word
        String word = generateWord(symbol.replace("_", ""));
        return word != null ? word + " " : symbol + " ";  // add space after each word
    }

    // Expand a production by randomly selecting one option and expanding each part
    // This is where the recursion happens
    private String expandProduction(List<String> productions, int depth) {
        // Pick a random production rule
        String production = productions.get(
                ThreadLocalRandom.current().nextInt(productions.size())
        );
        StringBuilder result = new StringBuilder();

        // Expand each part of the production
        for (String part : production.split(" ")) {
            result.append(expandSymbol(part, depth + 1));
        }

        return result.toString();
    }
}