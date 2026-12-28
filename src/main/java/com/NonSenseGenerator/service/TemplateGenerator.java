package com.NonSenseGenerator.service;

import com.NonSenseGenerator.model.Template;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Iterator;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Service responsible for generating text based on templates.
@Service
public class TemplateGenerator {
    private static final Logger logger = LoggerFactory.getLogger(TemplateGenerator.class);
    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\$\\{([A-Z]+)\\}");
    private final WordPicker wordPicker;
    
    @Autowired
    public TemplateGenerator(WordPicker wordPicker) {
        this.wordPicker = wordPicker;
    }
    
    // Generates text by replacing placeholders in a template with words.
    public String generate(String templateName, JsonNode words) {
        if (templateName == null || templateName.isBlank()) {
            throw new IllegalArgumentException("Template name cannot be empty");
        }
        if (words == null) {
            throw new IllegalArgumentException("Words cannot be null");
        }
        
        try {
            // Get the template content from the Template enum
            Template template = Template.fromName(templateName);
            String content = template.getContent();
            
            // Replace all placeholders with words
            return replacePlaceholders(content, words);
        } catch (IllegalArgumentException e) {
            logger.error("Error generating from template: {}", e.getMessage());
            throw e;
        }
    }
    
    //Replaces all placeholders in the template with appropriate words.
    private String replacePlaceholders(String content, JsonNode words) {
        StringBuffer result = new StringBuffer();
        Matcher matcher = PLACEHOLDER_PATTERN.matcher(content);
        
        while (matcher.find()) {
            String placeholder = matcher.group(1);
            String replacement = getWordForPlaceholder(placeholder, words);
            matcher.appendReplacement(result, Matcher.quoteReplacement("<b>"+replacement+"</b>")); // to make it bold
        }
        matcher.appendTail(result);
        
        return result.toString();
    }
    
    //Gets a word for a specific placeholder, either from the provided words or from WordPicker.
    private String getWordForPlaceholder(String placeholder, JsonNode words) {
        try {
            // Try to get a word from the provided JsonNode
            JsonNode wordArray = words.get(placeholder);
            if (wordArray != null && !wordArray.isEmpty()) {
                return handleWordArray(wordArray);
            }
            
            // If no word is found, use WordPicker
            return generateFromWordPicker(placeholder);
        } catch (Exception e) {
            logger.error("Error getting word for placeholder {}: {}", placeholder, e.getMessage());
            return placeholder; // Return the placeholder itself if we can't replace it
        }
    }
    
    //Picks a random word from the array and removes it to prevent repetition.
    private String handleWordArray(JsonNode wordArray) {
        //ThreadLocalRandom is used to  generate random numbers in a multi-threaded environment.
        // Read https://www.baeldung.com/java-thread-local-random
        int index = ThreadLocalRandom.current().nextInt(wordArray.size());
        String replacement = wordArray.get(index).asText();
        removeWordFromArray(wordArray, replacement);
        return replacement;
    }
    
    //Removes a word from the array after it's been used.
    private void removeWordFromArray(JsonNode wordArray, String word) {
        Iterator<JsonNode> it = wordArray.elements();
        while (it.hasNext()) {
            if (word.equals(it.next().asText())) {
                it.remove();
                break;
            }
        }
    }
    
    //Gets a random word from WordPicker if no word is available in the provided JsonNode.
    private String generateFromWordPicker(String placeholder) {
        try {
            WordPicker.enumGrammar varType = WordPicker.enumGrammar.valueOf(placeholder);
            return wordPicker.randomEntry(varType);
        } catch (IllegalArgumentException e) {
            logger.debug("No enum constant found for placeholder: {}", placeholder);
            return placeholder; // Return the placeholder itself if we can't replace it
        }
    }
}