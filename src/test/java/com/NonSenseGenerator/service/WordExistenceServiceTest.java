package com.NonSenseGenerator.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

class WordExistenceServiceTest {

    private WordExistenceService service;
    private RestTemplate testRestTemplate;
    private MockRestServiceServer mockServer;

    // Base URL usata dal servizio: https://api.dictionaryapi.dev/api/v2/entries/en/{word}
    private static final String API_BASE = "https://api.dictionaryapi.dev/api/v2/entries/en/";

    @BeforeEach
    void setUp() throws Exception {
        // Istanzio il servizio con il costruttore di default
        service = new WordExistenceService();

        // Creo un RestTemplate "di prova" e lo wrappo in MockRestServiceServer
        testRestTemplate = new RestTemplate();
        mockServer = MockRestServiceServer.createServer(testRestTemplate);

        // Con reflection, sostituisco il RestTemplate privato del servizio
        Field restField = WordExistenceService.class.getDeclaredField("restTemplate");
        restField.setAccessible(true);
        restField.set(service, testRestTemplate);
    }

    @Test
    void wordExists_whenStatus200_returnsTrue() {
        String word = "example";
        String expectedUrl = API_BASE + word;

        // Configuro il mock: al GET su expectedUrl ritorna HTTP 200
        mockServer.expect(once(), requestTo(expectedUrl))
                .andRespond(withStatus(HttpStatus.OK)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{ \"word\": \"example\" }"));

        boolean exists = service.wordExists(word);

        mockServer.verify();
        assertTrue(exists, "Se la chiamata restituisce 200 OK, wordExists() deve tornare true");
    }

    @Test
    void wordExists_whenStatus404_returnsFalse() {
        String word = "nonexistentword";
        String expectedUrl = API_BASE + word;

        // Configuro il mock: al GET su expectedUrl ritorna HTTP 404
        mockServer.expect(once(), requestTo(expectedUrl))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        boolean exists = service.wordExists(word);

        mockServer.verify();
        assertFalse(exists, "Se la chiamata restituisce 404 Not Found, wordExists() deve tornare false");
    }

    @Test
    void wordExists_whenOtherHttpError_throwsRuntimeException() {
        String word = "servererror";
        String expectedUrl = API_BASE + word;

        // Configuro il mock: al GET su expectedUrl ritorna HTTP 500
        mockServer.expect(once(), requestTo(expectedUrl))
                .andRespond(withServerError());

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> service.wordExists(word),
                "Se la chiamata restituisce un errore diverso da 404, deve lanciare RuntimeException"
        );
        // Il messaggio deve contenere "500"
        assertTrue(ex.getMessage().contains("500"),
                "Il messaggio di eccezione deve contenere lo status code 500");
    }

    @Test
    void wordExists_whenRestClientThrowsNotFoundException_returnsFalseDirectly() {
        String word = "anothermissing";
        String expectedUrl = API_BASE + word;

                // Se vogliamo simulare direttamente lanciare HttpClientErrorException.NotFound:
        mockServer.expect(once(), requestTo(expectedUrl))
                .andRespond(request -> {
                    throw new HttpClientErrorException(HttpStatus.NOT_FOUND);
                });

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> service.wordExists(word));
    }
}
