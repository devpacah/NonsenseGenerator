package com.NonSenseGenerator.controller;

import com.NonSenseGenerator.service.TextAnalysisFacade;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;


// This is the controller that handles all the web requests
// It's like the traffic cop of our application
@Controller

public class HomeController {
    // Logger to print stuff when things go wrong
    private static final Logger logger = LoggerFactory.getLogger(HomeController.class);

    private static final String INDEX_VIEW = "index";
    private static final String ERROR_MESSAGE = "errorMessage";
    private static final String DYNAMIC_TYPE = "Dynamic";
    private static final String TEMPLATE_TYPE = "Template";

    private final TextAnalysisFacade analysisFacade;

    public HomeController(TextAnalysisFacade analysisFacade) {
        this.analysisFacade = analysisFacade;
    }

    // This handles GET requests to the root URL "/"
    // just returns the index page
    @GetMapping("/")
    public String showForm() {
        return INDEX_VIEW;  // this maps to index.html in the templates folder
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public String handleMissingParams(MissingServletRequestParameterException ex, Model model) {
        String name = ex.getParameterName();
        String type = ex.getParameterType();
        String msg = String.format("Parameter '%s' of type %s is required but missing", name, type);

        model.addAttribute(ERROR_MESSAGE, msg);
        return INDEX_VIEW;
    }
    // This handles POST requests when the form is submitted
    @PostMapping("/")
    public String handleAnalyze(
            @RequestParam("text") String text,
            @RequestParam("generationType") String generationType,
            @RequestParam(value = "template", required = false) String template,
            Model model) {
        // Add input values to model so they stay in the form after submission
        this.addInputsToModel(model, text, template, generationType);

        // Make sure the user actually entered some text
        if (text == null || text.isBlank()) {
            model.addAttribute(ERROR_MESSAGE, "Text is required");
            return INDEX_VIEW;
        }
        if(text.length() > 150){ // 150 characters is the limit
            model.addAttribute(ERROR_MESSAGE, "Text is too long");
            return INDEX_VIEW;
        }

        try {
            // Do all the complicated stuff in this method
            processTextAnalysis(text, generationType, template, model);
        } catch (Exception e) {
            logger.error("Error processing text analysis: ", e);
            model.addAttribute(ERROR_MESSAGE, "Error: " + e.getMessage());
        }

        return INDEX_VIEW;  // always go back to the index page
    }

    // Helper method to add the form inputs back to the model
    // This way the form keeps the values after submission
    private void addInputsToModel(Model model, String text, String template, String generationType) {
        model.addAttribute("text", text);
        if (template != null) {
            model.addAttribute("template", template);
        }
        model.addAttribute("selectedOption", generationType);
    }

    // This does  text analysis
    private void processTextAnalysis(String text, String generationType, String template, Model model) throws Exception {
        // Step 1: Analyze syntax structure
        // This calls the Google Natural Language API
        JsonNode structure = analysisFacade.performAnalysis(text);
        if (structure == null) {
            model.addAttribute(ERROR_MESSAGE, "Syntax analysis failed");
            return;
        }
        logger.info("##### This is for debugging STRUCTURE: {}\n", structure.toPrettyString());
        // Step 2: Extract parts of speech
        // This pulls out nouns, verbs, etc.
        JsonNode extractedText = analysisFacade.extractText(structure);
        logger.info("##### This is for debugging EXTRACT TEXT: {}\n", extractedText.toPrettyString());
        // Step 3: Generate text
        // Either use a template or dynamic generation
        String generation = generateText(generationType, template, extractedText);
        logger.info("This is for debugging GENERATION: {}\n", generation);
        if (generation == null || generation.isEmpty()) {
            model.addAttribute(ERROR_MESSAGE, "Text generation failed");
            return;
        }

        // Step 4 & 5: Perform analysis and add results to model
        // This adds the results to the page
        addResultsToModel(model, generation, structure);
    }

    // Helper method to generate text based on the selected type

    private String generateText(String generationType, String template, JsonNode extractedText) {
        if (DYNAMIC_TYPE.equals(generationType)) {
            return analysisFacade.dynamicGeneration(extractedText);
        } else if (TEMPLATE_TYPE.equals(generationType)) {
            return analysisFacade.generateTemplate(template, extractedText);
        }
        throw new IllegalArgumentException("Unsupported generation type: " + generationType);
    }

    // Add all the results to the model so they show up on the page
    // This also does toxicity analysis and generates a syntax tree
    private void addResultsToModel(Model model, String generation, JsonNode structure) throws Exception {
        // Check if the generated text is toxic
        JsonNode toxicity = analysisFacade.performToxicityAnalysis(generation);
        logger.info("##### This is for debugging TOXICITY: {}\n", toxicity.toPrettyString());
        // Generate a syntax tree in format Json
        String treeJson = analysisFacade.syntaxTree(structure);
        logger.info("##### This is for debugging TREE JSON: {}\n", treeJson);
        // Add everything to the model
        // These will be available in the Thymeleaf template
        model.addAttribute("resultJson", generation);
        model.addAttribute("toxicity", toxicity.toString());
        model.addAttribute("treeJson", treeJson);
    }
}