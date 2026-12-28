package com.NonSenseGenerator.service;

import com.NonSenseGenerator.client.NaturalLanguageClient;
import com.NonSenseGenerator.generation.Dataset;
import com.NonSenseGenerator.generation.DynamicGenerator;
import com.NonSenseGenerator.generation.Template;
import com.NonSenseGenerator.generation.TemplateGenerator;
import com.NonSenseGenerator.generation.WordBag;
import com.NonSenseGenerator.model.AnalysisResult;
import com.NonSenseGenerator.model.AnalysisSource;
import com.NonSenseGenerator.model.GeneratedSentence;
import com.NonSenseGenerator.model.GenerationType;
import com.NonSenseGenerator.model.Language;
import com.NonSenseGenerator.model.Theme;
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
    private final Dataset dataset;

    public NonsenseService(SentenceAnalyzer analyzer, NaturalLanguageClient languageClient,
                           SentenceValidator validator, TemplateGenerator templateGenerator,
                           DynamicGenerator dynamicGenerator, SyntaxTreeBuilder treeBuilder, Dataset dataset) {
        this.analyzer = analyzer;
        this.languageClient = languageClient;
        this.validator = validator;
        this.templateGenerator = templateGenerator;
        this.dynamicGenerator = dynamicGenerator;
        this.treeBuilder = treeBuilder;
        this.dataset = dataset;
    }

    /** @param templateId only used, and then required, for {@link GenerationType#TEMPLATE} */
    public AnalysisResult process(String text, GenerationType type, int templateId, Theme theme, Language language) {
        if (text.isBlank()) {
            throw new UserInputException("error.no-text");
        }
        if (text.length() > MAX_LENGTH) {
            throw new UserInputException("error.too-long", MAX_LENGTH);
        }
        List<Template> templates = dataset.templates(language, theme);
        if (type == GenerationType.TEMPLATE && (templateId < 1 || templateId > templates.size())) {
            throw new UserInputException("error.template");
        }

        SentenceAnalyzer.Analysis analysis = analyzer.analyze(text, language);
        List<Token> tokens = analysis.tokens();
        validator.validate(tokens, language);

        WordBag words = new WordBag(tokens, dataset.vocabulary(language, theme));
        GeneratedSentence sentence = switch (type) {
            case TEMPLATE -> templateGenerator.generate(templates.get(templateId - 1), words);
            case DYNAMIC -> dynamicGenerator.generate(words);
        };
        // Only Google can rate toxicity. If it just failed, asking again would only add another wait.
        OptionalDouble toxicity = analysis.source() == AnalysisSource.GOOGLE
                ? languageClient.analyzeToxicity(sentence.text(), language) : OptionalDouble.empty();
        return new AnalysisResult(sentence, toxicity.isPresent() ? toxicity.getAsDouble() : null,
                treeBuilder.build(tokens), analysis.source());
    }
}
