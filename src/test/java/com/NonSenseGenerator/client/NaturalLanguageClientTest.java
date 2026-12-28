package com.NonSenseGenerator.client;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class NaturalLanguageClientTest {

    private static final String SYNTAX = "https://google.test/v1/documents:analyzeSyntax";
    private static final String MODERATE = "https://google.test/v1/documents:moderateText";

    private final RestClient.Builder builder = RestClient.builder().baseUrl("https://google.test");
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final NaturalLanguageClient client = new NaturalLanguageClient(builder.build(), "test-key");

    @Test
    void readsTokensAndIgnoresFieldsItDoesNotKnow() {
        server.expect(requestTo(SYNTAX))
                .andExpect(header("X-Goog-Api-Key", "test-key"))
                .andExpect(jsonPath("$.document.content").value("Cats sit"))
                .andRespond(withSuccess("""
                        {"language": "en", "sentences": [], "tokens": [
                          {"text": {"content": "Cats", "beginOffset": 0}, "lemma": "cat",
                           "partOfSpeech": {"tag": "NOUN", "number": "PLURAL"},
                           "dependencyEdge": {"headTokenIndex": 1, "label": "NSUBJ"}},
                          {"text": {"content": "sit"}, "lemma": "sit",
                           "partOfSpeech": {"tag": "VERB"}, "dependencyEdge": {"label": "ROOT"}}]}
                        """, MediaType.APPLICATION_JSON));

        var tokens = client.analyzeSyntax("Cats sit");

        assertThat(tokens).extracting("text", "tag", "head", "label").containsExactly(
                org.assertj.core.groups.Tuple.tuple("Cats", "NOUN", 1, "NSUBJ"),
                org.assertj.core.groups.Tuple.tuple("sit", "VERB", 0, "ROOT"));
    }

    @Test
    void hidesDetailsWhenSyntaxAnalysisFails() {
        server.expect(requestTo(SYNTAX))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST).body("API key not valid"));

        assertThatThrownBy(() -> client.analyzeSyntax("Cats sit"))
                .isInstanceOf(ServiceUnavailableException.class)
                .hasMessageContaining("unavailable")
                .hasMessageNotContaining("key");
    }

    @Test
    void explainsAMissingKeyWithoutCallingGoogle() {
        assertThatThrownBy(() -> new NaturalLanguageClient(builder.build(), "").analyzeSyntax("Cats sit"))
                .isInstanceOf(ServiceUnavailableException.class)
                .hasMessageContaining("GOOGLE_API_KEY");
        server.verify();
    }

    @Test
    void returnsToxicityAsAPercentage() {
        server.expect(requestTo(MODERATE)).andRespond(withSuccess("""
                {"moderationCategories": [{"name": "Insult", "confidence": 0.9},
                                          {"name": "Toxic", "confidence": 0.25}]}
                """, MediaType.APPLICATION_JSON));

        assertThat(client.analyzeToxicity("text")).hasValue(25.0);
    }

    @Test
    void toxicityIsEmptyWhenTheServiceTimesOut() {
        server.expect(requestTo(MODERATE)).andRespond(withException(new IOException("timeout")));

        assertThat(client.analyzeToxicity("text")).isEmpty();
    }

    @Test
    void toxicityIsEmptyWhenTheCategoryIsMissing() {
        server.expect(requestTo(MODERATE)).andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        assertThat(client.analyzeToxicity("text")).isEmpty();
    }
}
