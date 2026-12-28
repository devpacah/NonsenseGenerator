package com.NonSenseGenerator.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

// This service talks to Google's Natural Language API
@Service
public class NaturalLanguageService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final HttpHeaders headers;
    
    // API endpoints - these are from Google's documentation
    private static final String SYNTAX_URL = "https://language.googleapis.com/v1/documents:analyzeSyntax";
    private static final String TOXICITY_URL = "https://language.googleapis.com/v1/documents:moderateText";
    
    private final WordExistenceService wordExistenceService;
    
    // Constructor with dependency injection
    // The @Value annotation gets the API key from application.properties
    public NaturalLanguageService(@Value("${google.api.key}") String apiKey,
                                  WordExistenceService wordExistenceService,
                                  RestTemplate restTemplate,
                                  ObjectMapper objectMapper) {
        this.wordExistenceService = wordExistenceService;
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;

        // Initialize headers once to avoid creating them for every request
        // performance optimization
        this.headers = new HttpHeaders();
        this.headers.set("X-Goog-Api-Key", apiKey);  // add the API key to all requests
        this.headers.setContentType(MediaType.APPLICATION_JSON);
    }
    
    // Send text to Google's API for syntax analysis
    // This tells us the parts of speech, dependencies, etc.
    public JsonNode analyzeSyntax(String text) {
        // Create the request payload according to the API docs
        Map<String,Object> payload = Map.of(
                "document", Map.of(
                        "type", "PLAIN_TEXT",
                        "content", text,
                        "language", "en"
                ),
                "encodingType", "UTF8"
        );

        // Create the HTTP request and send it
        HttpEntity<Map<String,Object>> request = new HttpEntity<>(payload, headers);
        // Method POST
        return restTemplate.postForObject(SYNTAX_URL, request, JsonNode.class);
    }
    
    // Make sure the sentence is valid
    // This checks for unknown words and makes sure there's at least one noun and verb
    public void validateSentence(JsonNode syntaxJson) {
        JsonNode tokens = syntaxJson.path("tokens");
        if (tokens.isMissingNode() || !tokens.isArray()) {
            throw new IllegalArgumentException("Invalid syntax response: no tokens");
        }

        boolean[] flags = new boolean[2]; // [hasNoun, hasVerb]

        tokens.forEach(token -> {
            String tag = token.path("partOfSpeech").path("tag").asText();

            if ("NOUN".equals(tag) || "VERB".equals(tag)) {
                String word = token.path("text").path("content").asText();
                String lemma = token.path("lemma").asText();

                // Check if the word exists in the dictionary
                // This prevents nonsense words from being used
                // Words which starts with first letter Upper case are ignored (ex. Kitty)
                if (Character.isLowerCase(word.charAt(0))
                        && !"be".equals(lemma)
                        && !wordExistenceService.wordExists(word)) {
                    throw new IllegalArgumentException("Unknown word: " + word);
                }

                // Track if we've found a noun and verb
                if ("NOUN".equals(tag)) flags[0] = true;
                if ("VERB".equals(tag)) flags[1] = true;
            }
        });

        // Make sure we have at least one noun and verb
        // A sentence needs both to be valid
        if (!flags[0] && !flags[1]) {
            throw new IllegalArgumentException("Sentence must contain at least one noun and one verb");
        }
        if (!flags[0]) throw new IllegalArgumentException("Sentence must contain a noun");
        if (!flags[1]) throw new IllegalArgumentException("Sentence must contain a verb");
    }


    //https://cloud.google.com/natural-language/docs/reference/rest/v1/Token#Tag
    // Extract words by part of speech from the syntax analysis
    // This gives us nouns, verbs, etc. to use in our templates
    public JsonNode extractText(JsonNode structureSentence) {
        // Create a map to store words by part of speech
        Map<WordPicker.enumGrammar, List<String>> posMap = new EnumMap<>(WordPicker.enumGrammar.class);

        // Go through each token and add it to the appropriate list
        structureSentence.get("tokens").forEach(token -> {
            String tag = token.get("partOfSpeech").get("tag").asText();
            WordPicker.enumGrammar grammarType = getGrammarType(tag);

            if (grammarType != null) {
                posMap.computeIfAbsent(grammarType, k -> new ArrayList<>())
                        .add(token.get("text").get("content").asText());
            }
        });

        // Convert the map to JSON and return it
        return objectMapper.valueToTree(posMap);
    }

    // Convert Google's part of speech tags to our enum values
    // Not all tags are used - we only care about the main ones
    private WordPicker.enumGrammar getGrammarType(String tag) {
        return switch (tag) {
            case "VERB" -> WordPicker.enumGrammar.VERB;
            case "ADJ" -> WordPicker.enumGrammar.ADJ;
            case "NOUN" -> WordPicker.enumGrammar.NOUN;
            case "ADV" -> WordPicker.enumGrammar.ADV;
            case "ADP" -> WordPicker.enumGrammar.ADP;
            default -> null;
        };
    }

    // Check if text is toxic using Google's content moderation API
    public JsonNode analyzeToxicity(String text) {
        // Create the request payload
        Map<String,Object> payload = Map.of(
                "document", Map.of(
                        "type", "PLAIN_TEXT",
                        "content", text,
                        "language", "en"
                )
        );

        // Send the request to Google's API
        HttpEntity<Map<String,Object>> request = new HttpEntity<>(payload, headers);
        JsonNode response = restTemplate.postForObject(TOXICITY_URL, request, JsonNode.class);

        // Find the "Toxic" category in the response
        if (response != null && response.has("moderationCategories")) {
            for (JsonNode category : response.get("moderationCategories")) {
                if (category.has("name") && "Toxic".equals(category.get("name").asText())) {
                    return category;
                }
            }
        }
        throw new RuntimeException("The category 'Toxic' isn't present.");
    }
}