package com.NonSenseGenerator.service;

import com.NonSenseGenerator.client.NaturalLanguageClient;
import com.NonSenseGenerator.generation.DynamicGenerator;
import com.NonSenseGenerator.generation.TemplateGenerator;
import com.NonSenseGenerator.generation.WordBag;
import com.NonSenseGenerator.generation.WordPicker;
import com.NonSenseGenerator.model.AnalysisResult;
import com.NonSenseGenerator.model.AnalysisSource;
import com.NonSenseGenerator.model.GeneratedSentence;
import com.NonSenseGenerator.model.GenerationType;
import com.NonSenseGenerator.model.Template;
import com.NonSenseGenerator.model.Token;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.OptionalDouble;

/** Runs all the steps for one request: analyze, validate, generate, rate. */
@Service
public class NonsenseService {

    public static final int MAX_LENGTH = 150;

    private final SentenceAnalyzer analyzer;
    private final NaturalLanguageClient languageClient;
    private final SentenceValidator validator;
    private final TemplateGenerator templateGenerator;
    private final DynamicGenerator dynamicGenerator;
    private final SyntaxTreeBuilder treeBuilder;
    private final WordPicker wordPicker;

    public NonsenseService(SentenceAnalyzer analyzer, NaturalLanguageClient languageClient,
                           SentenceValidator validator,
                           TemplateGenerator templateGenerator, DynamicGenerator dynamicGenerator,
                           SyntaxTreeBuilder treeBuilder, WordPicker wordPicker) {
        this.analyzer = analyzer;
        this.languageClient = languageClient;
        this.validator = validator;
        this.templateGenerator = templateGenerator;
        this.dynamicGenerator = dynamicGenerator;
        this.treeBuilder = treeBuilder;
        this.wordPicker = wordPicker;
    }

    /** @param template only used, and then required, for {@link GenerationType#TEMPLATE} */
    public AnalysisResult process(String text, GenerationType type, Template template) {
        if (text.isBlank()) {
            throw new UserInputException("Please enter a sentence");
        }
        if (text.length() > MAX_LENGTH) {
            throw new UserInputException("The text can have at most " + MAX_LENGTH + " characters");
        }
        if (type == GenerationType.TEMPLATE && template == null) {
            throw new UserInputException("Please choose a template");
        }

        SentenceAnalyzer.Analysis analysis = analyzer.analyze(text);
        List<Token> tokens = analysis.tokens();
        validator.validate(tokens);

        WordBag words = new WordBag(tokens, wordPicker);
        GeneratedSentence sentence = switch (type) {
            case TEMPLATE -> templateGenerator.generate(template, words);
            case DYNAMIC -> dynamicGenerator.generate(words);
        };
        // Only Google can rate toxicity. If it just failed, asking again would only add another wait.
        OptionalDouble toxicity = analysis.source() == AnalysisSource.GOOGLE
                ? languageClient.analyzeToxicity(sentence.text()) : OptionalDouble.empty();
        return new AnalysisResult(sentence,
                toxicity.isPresent() ? toxicity.getAsDouble() : null,
                treeBuilder.build(tokens), analysis.source());
    }
}
