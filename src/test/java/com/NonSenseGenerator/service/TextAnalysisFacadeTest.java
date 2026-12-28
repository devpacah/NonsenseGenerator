package com.NonSenseGenerator.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class TextAnalysisFacadeTest {

    @Mock
    private NaturalLanguageService nlService;

    @Mock
    private TemplateGenerator templateGenerator;

    @Mock
    private SyntaxTreeService syntaxTreeService;  // anche se non usato in facade, serve per il costruttore

    @Mock
    private DynamicGenerationService dynamicGenerationService;

    @InjectMocks
    private TextAnalysisFacade facade;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // ==== performToxicityAnalysis ====

    @Test
    public void performToxicityAnalysis_nullText_throws() {
        assertThrows(IllegalArgumentException.class, () -> {
            facade.performToxicityAnalysis(null);
        });
    }

    @Test
    public void performToxicityAnalysis_blankText_throws() {
        assertThrows(IllegalArgumentException.class, () -> {
            facade.performToxicityAnalysis("   ");
        });
    }

    @Test
    public void performToxicityAnalysis_validText_returnsJsonNode() {
        // Arrange
        String input = "Some text";
        JsonNode fakeResult = mock(JsonNode.class);
        when(nlService.analyzeToxicity(input)).thenReturn(fakeResult);

        // Act
        JsonNode result = facade.performToxicityAnalysis(input);

        // Assert
        assertSame(fakeResult, result);
        verify(nlService, times(1)).analyzeToxicity(input);
    }

    // ==== generateTemplate ====

    @Test
    public void generateTemplate_callsTemplateGenerator() {
        // Arrange
        String templateName = "GREETING";
        JsonNode wordsNode = mock(JsonNode.class);
        String expected = "Hello, world!";
        when(templateGenerator.generate(templateName, wordsNode)).thenReturn(expected);

        // Act
        String actual = facade.generateTemplate(templateName, wordsNode);

        // Assert
        assertEquals(expected, actual);
        verify(templateGenerator, times(1)).generate(templateName, wordsNode);
    }

    // ==== dynamicGeneration ====

    @Test
    public void dynamicGeneration_callsDynamicGenerationService() {
        // Arrange
        JsonNode wordsNode = mock(JsonNode.class);
        String expectedSentence = "This is dynamic.";
        when(dynamicGenerationService.generateSentence(wordsNode)).thenReturn(expectedSentence);

        // Act
        String actual = facade.dynamicGeneration(wordsNode);

        // Assert
        assertEquals(expectedSentence, actual);
        verify(dynamicGenerationService, times(1)).generateSentence(wordsNode);
    }
}
