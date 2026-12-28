package com.NonSenseGenerator.service;

import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import org.springframework.core.io.Resource;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class WordPicker {
    public enum enumGrammar{ // just a reminder that these are static costant
        NOUN,
        ADJ,
        VERB,
        PLACE,
        ADV,
        ADP,
        CONJ,
        DET,
        PRON;
    }
    private static final Random RANDOM = new Random();
    private List<String> noun;
    private List<String> adjective;
    private List<String> verb;
    private List<String> place;
    private List<String> adverb;
    private List<String> adposition;
    private List<String> conjunction;
    private List<String> determiner;
    private List<String> pronoun;

    private final ResourceLoader resourceLoader;
    public WordPicker(ResourceLoader resourceLoader) throws IOException {
        this.resourceLoader = resourceLoader;
        loadWords();
    }

    private void loadWords() throws IOException {
        noun        = loadWords("classpath:static/dataset/nouns.txt");
        adjective   = loadWords("classpath:static/dataset/adjectives.txt");
        verb        = loadWords("classpath:static/dataset/verbs.txt");
        place       = loadWords("classpath:static/dataset/places.txt");
        adverb      = loadWords("classpath:static/dataset/adverbs.txt");
        adposition  = loadWords("classpath:static/dataset/adpositions.txt");
        conjunction = loadWords("classpath:static/dataset/conjunctions.txt");
        determiner  = loadWords("classpath:static/dataset/determiners.txt");
        pronoun     = loadWords("classpath:static/dataset/pronouns.txt");
    }


    private List<String> loadWords(String resourcePath) throws IOException {
        Resource resource = resourceLoader.getResource(resourcePath);
        if (!resource.isReadable()){
            throw new IOException("Resource not found or not readable on classpath: " + resourcePath);
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            return reader.lines()
                    .filter(line -> !line.isBlank())
                    .collect(Collectors.toList());
        }
    }

    public String randomEntry(enumGrammar enumValue ) {
        List<String> wordList = switch (enumValue) {
            case NOUN -> noun;
            case ADJ -> adjective;
            case VERB -> verb;
            case PLACE -> place;
            case ADV -> adverb;
            case ADP -> adposition;
            case CONJ -> conjunction;
            case DET -> determiner;
            case PRON -> pronoun;
        };
        if (wordList.isEmpty()) {
            throw new IllegalStateException("No words available for: " + enumValue);
        }
        return wordList.get(RANDOM.nextInt(wordList.size()));
    }
}
