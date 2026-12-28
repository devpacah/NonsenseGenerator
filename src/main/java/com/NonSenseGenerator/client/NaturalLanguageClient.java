package com.NonSenseGenerator.client;

import com.NonSenseGenerator.model.Gender;
import com.NonSenseGenerator.model.Language;
import com.NonSenseGenerator.model.Token;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

/** Talks to the Google Cloud Natural Language API. */
@Component
public class NaturalLanguageClient {

    private static final Logger logger = LoggerFactory.getLogger(NaturalLanguageClient.class);

    private final RestClient restClient;
    private final String apiKey;

    public NaturalLanguageClient(@Qualifier("googleRestClient") RestClient restClient,
                                 @Value("${google.api.key}") String apiKey) {
        this.restClient = restClient;
        this.apiKey = apiKey;
    }

    public boolean isConfigured() {
        return !apiKey.isBlank();
    }

    /** Splits the text into tokens with their part of speech and place in the sentence. */
    public List<Token> analyzeSyntax(String text, Language language) {
        SyntaxResponse response;
        try {
            response = post("/v1/documents:analyzeSyntax",
                    Map.of("document", document(text, language), "encodingType", "UTF8"), SyntaxResponse.class);
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("Google syntax analysis failed: " + e.getMessage(), e);
        }
        if (response == null || response.tokens() == null) {
            throw new ServiceUnavailableException("Google syntax analysis returned no tokens", null);
        }
        return response.tokens().stream().map(TokenDto::toToken).toList();
    }

    /** Toxicity as a percentage, or empty if it could not be determined. Never fails the request. */
    public OptionalDouble analyzeToxicity(String text, Language language) {
        try {
            ModerationResponse response = post("/v1/documents:moderateText",
                    Map.of("document", document(text, language)), ModerationResponse.class);
            if (response != null && response.moderationCategories() != null) {
                return response.moderationCategories().stream()
                        .filter(category -> "Toxic".equals(category.name()) && category.confidence() != null)
                        .mapToDouble(category -> Math.clamp(category.confidence() * 100, 0.0, 100.0))
                        .findFirst();
            }
        } catch (RestClientException e) {
            logger.warn("Toxicity check failed: {}", e.getMessage());
        }
        return OptionalDouble.empty();
    }

    private <T> T post(String path, Object body, Class<T> responseType) {
        return restClient.post()
                .uri(path)
                .header("X-Goog-Api-Key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(responseType);
    }

    private static Map<String, String> document(String text, Language language) {
        return Map.of("type", "PLAIN_TEXT", "content", text, "language", language.code());
    }

    // The parts of Google's JSON that we use.
    // https://cloud.google.com/natural-language/docs/reference/rest/v1/Token
    record SyntaxResponse(List<TokenDto> tokens) {
    }

    record TokenDto(TextDto text, PartOfSpeechDto partOfSpeech, EdgeDto dependencyEdge, String lemma) {
        Token toToken() {
            // Google may leave out fields that have their default value, such as head index 0
            int head = dependencyEdge == null || dependencyEdge.headTokenIndex() == null
                    ? 0 : dependencyEdge.headTokenIndex();
            return new Token(
                    text == null || text.content() == null ? "" : text.content(),
                    lemma == null ? "" : lemma,
                    partOfSpeech == null || partOfSpeech.tag() == null ? "UNKNOWN" : partOfSpeech.tag(),
                    head,
                    dependencyEdge == null || dependencyEdge.label() == null ? "UNKNOWN" : dependencyEdge.label(),
                    partOfSpeech != null && "PROPER".equals(partOfSpeech.proper()),
                    partOfSpeech == null ? null : toGender(partOfSpeech.gender()), -1);
        }

        private static Gender toGender(String gender) {
            return switch (gender) {
                case "MASCULINE" -> Gender.MASCULINE;
                case "FEMININE" -> Gender.FEMININE;
                case null, default -> null;
            };
        }
    }

    record TextDto(String content) {
    }

    record PartOfSpeechDto(String tag, String proper, String gender) {
    }

    record EdgeDto(Integer headTokenIndex, String label) {
    }

    record ModerationResponse(List<CategoryDto> moderationCategories) {
    }

    record CategoryDto(String name, Double confidence) {
    }
}
