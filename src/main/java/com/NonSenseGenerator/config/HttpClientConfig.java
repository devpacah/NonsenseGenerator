package com.NonSenseGenerator.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

/** HTTP clients for the external services. Both have timeouts so a slow service cannot hang a request. */
@Configuration
public class HttpClientConfig {

    private final JdkClientHttpRequestFactory requestFactory;

    public HttpClientConfig(@Value("${http.client.connect-timeout}") Duration connectTimeout,
                            @Value("${http.client.read-timeout}") Duration readTimeout) {
        requestFactory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(connectTimeout).build());
        requestFactory.setReadTimeout(readTimeout);
    }

    @Bean
    RestClient googleRestClient(@Value("${google.api.base-url}") String baseUrl) {
        return RestClient.builder().requestFactory(requestFactory).baseUrl(baseUrl).build();
    }

    @Bean
    RestClient dictionaryRestClient(@Value("${dictionary.api.base-url}") String baseUrl) {
        return RestClient.builder().requestFactory(requestFactory).baseUrl(baseUrl).build();
    }
}
