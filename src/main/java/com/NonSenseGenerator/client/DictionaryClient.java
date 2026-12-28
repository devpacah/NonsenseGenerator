package com.NonSenseGenerator.client;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.util.Locale;

/** Checks words against the Free Dictionary API and remembers the answers. */
@Component
public class DictionaryClient {

    private static final Logger logger = LoggerFactory.getLogger(DictionaryClient.class);

    private final RestClient restClient;
    private final Cache<String, Boolean> cache = Caffeine.newBuilder()
            .maximumSize(10_000)
            .expireAfterWrite(Duration.ofDays(1))
            .build();

    public DictionaryClient(@Qualifier("dictionaryRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    /**
     * Returns false only when the dictionary says the word does not exist. If the dictionary cannot
     * answer, the word is accepted: a dictionary outage should not stop the application.
     */
    public boolean isKnown(String word) {
        String key = word.toLowerCase(Locale.ROOT);
        Boolean cached = cache.getIfPresent(key);
        if (cached != null) {
            return cached;
        }
        try {
            restClient.get().uri("/api/v2/entries/en/{word}", key).retrieve().toBodilessEntity();
            cache.put(key, true);
            return true;
        } catch (HttpClientErrorException.NotFound e) {
            cache.put(key, false);
            return false;
        } catch (RestClientException e) {
            logger.warn("Dictionary lookup failed, accepting the word: {}", e.getClass().getSimpleName());
            return true; // not cached, so the next request tries again
        }
    }
}
