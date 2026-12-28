package com.NonSenseGenerator.controller;

import com.NonSenseGenerator.service.TextAnalysisFacade;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.Model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HomeControllerTest {
    @Mock
    private TextAnalysisFacade analysisFacade;

    @InjectMocks
    private HomeController controller;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private JsonNode mockJsonNode;

    @BeforeEach
    void setup() throws Exception {
        mockJsonNode = objectMapper.readTree("{\"tokens\":[]}");
    }

    @Nested
    class WhenShowingForm {
        @BeforeEach
        void setup() {
            analysisFacade = mock(TextAnalysisFacade.class);
            controller = new HomeController(analysisFacade);
        }

        @Test
        void ShowFormTest() {
            String result = controller.showForm();
            assertEquals("index", result);
        }
    }

    @Nested
    class WhenHandlingAnalyze {
        @Mock
        private Model model;

        @BeforeEach
        void setup() {
            model = mock(Model.class);
        }

        @Test
        void HandleAnalyzeTest_withEmptyText() {
            String result = controller.handleAnalyze("", "Dynamic", "", model);
            assertEquals("index", result);
            verify(model).addAttribute(eq("errorMessage"), anyString());
        }

        @Test
        void HandleAnalyzeTest_withExcedingLength() {
            String longText = "a".repeat(151);
            String result = controller.handleAnalyze(longText, "Dynamic", "", model);
            assertEquals("index", result);
            verify(model).addAttribute(eq("errorMessage"), anyString());
        }
    }

    @Nested
    class WhenAddingInputsToModel {
        @Mock
        private Model model;

        @BeforeEach
        void setup() throws Exception {
            model = mock(Model.class);
            controller = new HomeController(analysisFacade);

            // Common stubs for all tests
            when(analysisFacade.performAnalysis(anyString())).thenReturn(mockJsonNode);
            when(analysisFacade.extractText(any(JsonNode.class))).thenReturn(mockJsonNode);
            when(analysisFacade.performToxicityAnalysis(anyString())).thenReturn(mockJsonNode);
            when(analysisFacade.syntaxTree(any())).thenReturn("{}");
        }

        @Test
        void AddInputsToModelTest_withTemplate() {
            // Stub specifically for template generation
            when(analysisFacade.generateTemplate(anyString(), any())).thenReturn("Generated text");

            String text = "Testo di esempio";
            String template = "TEMPLATE_1";
            String generationType = "Template";

            controller.handleAnalyze(text, generationType, template, model);

            verify(model).addAttribute("text", text);
            verify(model).addAttribute("template", template);
            verify(model).addAttribute("selectedOption", generationType);
        }

        @Test
        void AddInputsToModelTest_withoutTemplate() {
            // Stub specifically for dynamic generation
            when(analysisFacade.dynamicGeneration(any())).thenReturn("Generated text");

            String text = "Testo di esempio";
            String template = null;
            String generationType = "Dynamic";

            controller.handleAnalyze(text, generationType, template, model);

            verify(model).addAttribute("text", text);
            verify(model, never()).addAttribute(eq("template"), any());
            verify(model).addAttribute("selectedOption", generationType);
        }
    }
}