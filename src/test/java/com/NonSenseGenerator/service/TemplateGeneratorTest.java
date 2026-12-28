package com.NonSenseGenerator.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class TemplateGeneratorTest {

    @Mock
    private WordPicker wordPicker;

    private TemplateGenerator templateGenerator;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        templateGenerator = new TemplateGenerator(wordPicker);
        objectMapper = new ObjectMapper();
    }

    @Test
    void generate_WithValidTemplateAndWords_ReturnsGeneratedText() {
        // Arrange
        String templateName = "TEMPLATE_1";
        ObjectNode words = objectMapper.createObjectNode();
        
        // Create arrays for each part of speech
        ArrayNode nouns = objectMapper.createArrayNode();
        nouns.add("spaceship");
        nouns.add("asteroid");
        
        ArrayNode adjectives = objectMapper.createArrayNode();
        adjectives.add("massive");
        
        ArrayNode verbs = objectMapper.createArrayNode();
        verbs.add("navigate");
        
        ArrayNode adverbs = objectMapper.createArrayNode();
        adverbs.add("carefully");
        
        ArrayNode adpositions = objectMapper.createArrayNode();
        adpositions.add("through");
        
        ArrayNode places = objectMapper.createArrayNode();
        places.add("Jupiter");
        
        // Add arrays to words object
        words.set("NOUN", nouns);
        words.set("ADJ", adjectives);
        words.set("VERB", verbs);
        words.set("ADV", adverbs);
        words.set("ADP", adpositions);
        words.set("PLACE", places);
        
        // Mock WordPicker for any missing parts of speech
        when(wordPicker.randomEntry(any())).thenReturn("default");

        // Act
        String result = templateGenerator.generate(templateName, words);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("spaceship"));
        assertTrue(result.contains("massive"));
        assertTrue(result.contains("navigate"));
        assertTrue(result.contains("carefully"));
        assertTrue(result.contains("through"));
        assertTrue(result.contains("asteroid"));
        assertTrue(result.contains("Jupiter"));
    }

    @Test
    void generate_WithMissingWords_UsesWordPicker() {
        // Arrange
        String templateName = "TEMPLATE_1";
        ObjectNode words = objectMapper.createObjectNode();
        
        // Only provide some words
        ArrayNode nouns = objectMapper.createArrayNode();
        nouns.add("spaceship");
        words.set("NOUN", nouns);
        
        // Mock WordPicker for missing parts of speech
        when(wordPicker.randomEntry(WordPicker.enumGrammar.ADJ)).thenReturn("futuristic");
        when(wordPicker.randomEntry(WordPicker.enumGrammar.VERB)).thenReturn("explore");
        when(wordPicker.randomEntry(WordPicker.enumGrammar.ADV)).thenReturn("boldly");
        when(wordPicker.randomEntry(WordPicker.enumGrammar.ADP)).thenReturn("beyond");
        when(wordPicker.randomEntry(WordPicker.enumGrammar.PLACE)).thenReturn("Mars");

        // Act
        String result = templateGenerator.generate(templateName, words);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("spaceship"));
        assertTrue(result.contains("futuristic") || result.contains("explore") || 
                   result.contains("boldly") || result.contains("beyond") || 
                   result.contains("Mars"));
    }

    @Test
    void generate_WithInvalidTemplate_ThrowsException() {
        // Arrange
        String templateName = null;
        ObjectNode words = objectMapper.createObjectNode();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            templateGenerator.generate(templateName, words);
        });
    }

    @Test
    void generate_WithNullTemplate_ThrowsException() {
        // Arrange
        ObjectNode words = objectMapper.createObjectNode();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            templateGenerator.generate(null, words);
        });
    }

    @Test
    void generate_WithNullWords_ThrowsException() {
        // Arrange
        String templateName = "TEMPLATE_1";

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            templateGenerator.generate(templateName, null);
        });
    }
}