package com.NonSenseGenerator.controller;

import com.NonSenseGenerator.client.DictionaryClient;
import com.NonSenseGenerator.client.NaturalLanguageClient;
import com.NonSenseGenerator.client.ServiceUnavailableException;
import com.NonSenseGenerator.model.Token;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;
import java.util.OptionalDouble;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Runs the whole application, with only the two external services replaced. */
@SpringBootTest
@AutoConfigureMockMvc
class HomeControllerTest {

    @Autowired
    private MockMvc mvc;
    @MockitoBean
    private NaturalLanguageClient languageClient;
    @MockitoBean
    private DictionaryClient dictionary;

    @BeforeEach
    void setUp() {
        when(dictionary.isKnown(anyString())).thenReturn(true);
        when(languageClient.analyzeToxicity(anyString())).thenReturn(OptionalDouble.of(12.34));
        userTyped("cat", "sits");
    }

    private void userTyped(String noun, String verb) {
        when(languageClient.analyzeSyntax(anyString())).thenReturn(List.of(
                new Token(noun, noun, "NOUN", 1, "NSUBJ"), new Token(verb, verb, "VERB", 1, "ROOT")));
    }

    private ResultActions submit(String text, String type, String template) throws Exception {
        return mvc.perform(post("/").param("text", text)
                .param("generationType", type).param("template", template));
    }

    @Test
    void showsTheForm() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Captain [noun] ordered")));
    }

    @Test
    void showsAllResults() throws Exception {
        for (String type : List.of("TEMPLATE", "DYNAMIC")) {
            submit("The cat sits", type, "TEMPLATE_1").andExpect(status().isOk())
                    .andExpect(content().string(containsString("12.3%")))
                    .andExpect(content().string(containsString("data-tree=")));
        }
    }

    @Test
    void escapesTheWordsOfTheUser() throws Exception {
        userTyped("<img/src=x/onerror=alert(1)>", "<script>");

        for (String type : List.of("TEMPLATE", "DYNAMIC")) {
            submit("anything", type, "TEMPLATE_8").andExpect(status().isOk())
                    .andExpect(content().string(not(containsString("<img/src=x"))))
                    .andExpect(content().string(not(containsString("<script></"))))
                    .andExpect(content().string(containsString("&lt;script&gt;")));
        }
    }

    @Test
    void keepsTheSentenceWhenToxicityIsUnavailable() throws Exception {
        when(languageClient.analyzeToxicity(anyString())).thenReturn(OptionalDouble.empty());

        submit("The cat sits", "TEMPLATE", "TEMPLATE_1").andExpect(status().isOk())
                .andExpect(content().string(containsString("Captain ")))
                .andExpect(content().string(containsString("Not available")));
    }

    @Test
    void rejectsBadInputWithoutCallingGoogle() throws Exception {
        org.mockito.Mockito.reset(languageClient);
        assertRejected(submit("  ", "DYNAMIC", ""), "Please enter a sentence");
        assertRejected(submit("a".repeat(151), "DYNAMIC", ""), "at most 150");
        assertRejected(submit("The cat sits", "OTHER", ""), "valid generation type");
        assertRejected(submit("The cat sits", "TEMPLATE", "TEMPLATE_99"), "valid template");
        assertRejected(mvc.perform(post("/")), "valid generation type");
        verifyNoInteractions(languageClient);
    }

    private static void assertRejected(ResultActions result, String message) throws Exception {
        result.andExpect(status().isBadRequest()).andExpect(content().string(containsString(message)));
    }

    @Test
    void countsALineBreakAsOneCharacter() throws Exception {
        submit("a".repeat(148) + "\r\nb", "DYNAMIC", "").andExpect(status().isOk());
    }

    @Test
    void showsAFriendlyMessageWhenGoogleFails() throws Exception {
        when(languageClient.analyzeSyntax(anyString()))
                .thenThrow(new ServiceUnavailableException("Try again later", new RuntimeException("secret detail")));

        submit("The cat sits", "DYNAMIC", "").andExpect(status().isServiceUnavailable())
                .andExpect(content().string(containsString("Try again later")))
                .andExpect(content().string(not(containsString("secret detail"))));
    }

    @Test
    void doesNotServeTheDatasets() throws Exception {
        mvc.perform(get("/dataset/nouns.txt")).andExpect(status().isNotFound());
    }
}
