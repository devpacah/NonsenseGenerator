package com.NonSenseGenerator.tagger;

import com.NonSenseGenerator.model.Language;
import opennlp.tools.lemmatizer.LemmatizerModel;
import opennlp.tools.postag.POSModel;
import opennlp.tools.sentdetect.SentenceModel;
import opennlp.tools.tokenize.TokenizerModel;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;

/** The OpenNLP models of one language. They can be shared between threads; the tools made from them cannot. */
record LanguageModels(SentenceModel sentence, TokenizerModel tokens, POSModel pos, LemmatizerModel lemmas) {

    static LanguageModels load(Language language) throws IOException {
        String corpus = switch (language) {
            case ENGLISH -> "en-ud-ewt";
            case ITALIAN -> "it-ud-vit";
        };
        try (InputStream sentence = open(corpus, "sentence"); InputStream tokens = open(corpus, "tokens");
             InputStream pos = open(corpus, "pos"); InputStream lemmas = open(corpus, "lemmas")) {
            return new LanguageModels(new SentenceModel(sentence), new TokenizerModel(tokens),
                    new POSModel(pos), new LemmatizerModel(lemmas));
        }
    }

    private static InputStream open(String corpus, String model) throws IOException {
        return new ClassPathResource("opennlp-%s-%s-1.4-3.0.1.bin".formatted(corpus, model)).getInputStream();
    }
}
