package com.NonSenseGenerator.service;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TextAnalysisFacade {
    private final NaturalLanguageService nlService;
    private final TemplateGenerator templateGenerator;
    private final SyntaxTreeService syntaxTreeService;
    private final DynamicGenerationService dynamicGenerationService;
    @Autowired
    public TextAnalysisFacade(NaturalLanguageService nlService, TemplateGenerator templateGenerator, SyntaxTreeService syntaxTreeService, DynamicGenerationService dynamicGenerationService) {
        this.nlService = nlService;
        this.templateGenerator = templateGenerator;
        this.syntaxTreeService = syntaxTreeService;
        this.dynamicGenerationService = dynamicGenerationService;
    }
    public JsonNode performAnalysis(String text) throws Exception {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Text cannot be empty");
        }
        JsonNode structure = nlService.analyzeSyntax(text);
        nlService.validateSentence(structure);
        return structure;
    }
    public JsonNode extractText(JsonNode structure){
        return nlService.extractText(structure);
    }
    // returns Json syntax tree, the client will process it and use D3.js to create a graph tree
    public String syntaxTree(JsonNode structure) throws Exception {
        return syntaxTreeService.buildAndSerializeTree(structure.path("tokens"));
    }
    //Performs toxicity analysis on the provided text
    public JsonNode performToxicityAnalysis(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Text cannot be empty");
        }
        return nlService.analyzeToxicity(text);
    }
    public String generateTemplate(String template, JsonNode words) {
        if (template == null || template.isBlank()) {
            throw new IllegalArgumentException("Template cannot be empty");
        }
        return templateGenerator.generate(template, words);
    }
    public String dynamicGeneration(JsonNode words){ // if DYNAMIC option is selected
        return dynamicGenerationService.generateSentence(words);
    }
}