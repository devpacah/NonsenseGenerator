package com.NonSenseGenerator.service;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Service
public class WordExistenceService {

    private static final String API_URL = "https://api.dictionaryapi.dev/api/v2/entries/en/";
    private final RestTemplate restTemplate;

    public WordExistenceService() {
        this.restTemplate = new RestTemplate();
    }

    public boolean wordExists(String word) {
        String url = API_URL + word;
        try {
            // Request with method GET
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            return response.getStatusCode() == HttpStatus.OK; // OK == 200, the word exists
        } catch (HttpClientErrorException.NotFound e) {
            return false; // the word doesn't exist
        } catch (HttpClientErrorException e) {
            throw new RuntimeException("API error: " + e.getStatusCode());
        }
    }
}
