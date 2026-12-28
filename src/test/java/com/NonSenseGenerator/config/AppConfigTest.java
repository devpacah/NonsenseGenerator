package com.NonSenseGenerator.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;

class AppConfigTest {
    @Test
    void RestTemplateBeanCreationTest() {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);

        RestTemplate restTemplate = context.getBean(RestTemplate.class);

        assertNotNull(restTemplate);

        context.close();
    }

    @Test
    void ObjectMapperBeanCreationTest() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            ObjectMapper objectMapper = context.getBean(ObjectMapper.class);
            assertNotNull(objectMapper, "ObjectMapper bean should not be null");

            String json = "{\"key\": \"value\"}";
            try {
                String value = objectMapper.readTree(json).get("key").asText();
                assertEquals("value", value, "ObjectMapper should parse JSON correctly");
            } catch (Exception e) {
                fail("ObjectMapper failed to parse JSON: " + e.getMessage());
            }
        }
    }
}