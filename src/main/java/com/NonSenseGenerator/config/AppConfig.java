package com.NonSenseGenerator.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;

// This class sets up some stuff we need throughout the app
@Configuration
public class AppConfig {

    // RestTemplate helps us make HTTP requests
    // I copied this from StackOverflow
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    // ObjectMapper converts Java objects to JSON and back
    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}