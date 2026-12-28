package com.NonSenseGenerator.client;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.ExpectedCount;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class DictionaryClientTest {

    private final RestClient.Builder builder = RestClient.builder().baseUrl("https://dict.test");
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final DictionaryClient client = new DictionaryClient(builder.build());

    @Test
    void asksOnlyOnceForAKnownWord() {
        server.expect(ExpectedCount.once(), requestTo("https://dict.test/api/v2/entries/en/cat"))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        assertThat(client.isKnown("cat")).isTrue();
        assertThat(client.isKnown("Cat")).isTrue();
        server.verify();
    }

    @Test
    void asksOnlyOnceForAnUnknownWord() {
        server.expect(ExpectedCount.once(), requestTo("https://dict.test/api/v2/entries/en/blorf"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThat(client.isKnown("blorf")).isFalse();
        assertThat(client.isKnown("blorf")).isFalse();
        server.verify();
    }

    @Test
    void acceptsTheWordDuringAnOutageAndAsksAgainLater() {
        server.expect(requestTo("https://dict.test/api/v2/entries/en/blorf")).andRespond(withServerError());
        server.expect(requestTo("https://dict.test/api/v2/entries/en/blorf"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThat(client.isKnown("blorf")).isTrue();
        assertThat(client.isKnown("blorf")).isFalse();
    }

    @Test
    void encodesWordsSoTheyCannotChangeThePath() {
        server.expect(requestTo("https://dict.test/api/v2/entries/en/..%2Fx%3Fy"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThat(client.isKnown("../x?y")).isFalse();
    }
}
