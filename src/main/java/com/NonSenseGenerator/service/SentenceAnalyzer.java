package com.NonSenseGenerator.service;

import com.NonSenseGenerator.client.NaturalLanguageClient;
import com.NonSenseGenerator.client.ServiceUnavailableException;
import com.NonSenseGenerator.model.AnalysisSource;
import com.NonSenseGenerator.model.Language;
import com.NonSenseGenerator.model.Token;
import com.NonSenseGenerator.tagger.LocalTagger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/** Analyzes with Google when there is a key, and with the built-in tagger when that is not possible. */
@Component
public class SentenceAnalyzer {

    private static final Logger logger = LoggerFactory.getLogger(SentenceAnalyzer.class);

    private final NaturalLanguageClient google;
    private final LocalTagger localTagger;

    public SentenceAnalyzer(NaturalLanguageClient google, LocalTagger localTagger) {
        this.google = google;
        this.localTagger = localTagger;
        logger.info(google.isConfigured()
                ? "Google API key found: using Google Natural Language"
                : "No Google API key (GOOGLE_API_KEY): using the built-in tagger");
    }

    public record Analysis(List<Token> tokens, AnalysisSource source) {
    }

    public Analysis analyze(String text, Language language) {
        if (!google.isConfigured()) {
            return new Analysis(localTagger.analyze(text, language), AnalysisSource.LOCAL);
        }
        try {
            return new Analysis(google.analyzeSyntax(text, language), AnalysisSource.GOOGLE);
        } catch (ServiceUnavailableException e) {
            logger.warn("Using the built-in tagger instead. {}", e.getMessage());
            return new Analysis(localTagger.analyze(text, language), AnalysisSource.LOCAL_AFTER_FAILURE);
        }
    }
}
