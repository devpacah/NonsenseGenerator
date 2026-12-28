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
import org.springframework.core.io.support.PropertiesLoaderUtils;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;
import java.util.Locale;
import java.util.OptionalDouble;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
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
        when(languageClient.isConfigured()).thenReturn(true);
        when(dictionary.isKnown(anyString())).thenReturn(true);
        when(languageClient.analyzeToxicity(anyString(), any())).thenReturn(OptionalDouble.of(12.34));
        userTyped("cat", "sits");
    }

    private void userTyped(String noun, String verb) {
        when(languageClient.analyzeSyntax(anyString(), any())).thenReturn(List.of(
                new Token(noun, noun, "NOUN", 1, "NSUBJ"), new Token(verb, verb, "VERB", 1, "ROOT")));
    }

    private ResultActions submit(String text, String type, String template) throws Exception {
        return mvc.perform(post("/").param("text", text)
                .param("generationType", type).param("template", template));
    }

    @Test
    void showsTheForm() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Captain [noun] ordered the [adjective]")));
    }

    @Test
    void everyThemeHasItsOwnTemplates() throws Exception {
        mvc.perform(get("/")).andExpect(content().string(containsString("data-theme=\"OFFICE\"")))
                .andExpect(content().string(containsString("As per my last email")))
                .andExpect(content().string(containsString("Long ago in [place]")));
        mvc.perform(post("/").param("text", "The cat sits").param("generationType", "TEMPLATE")
                        .param("template", "8").param("theme", "FANTASY")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Every knight in ")));
    }

    @Test
    void showsAllResults() throws Exception {
        for (String type : List.of("TEMPLATE", "DYNAMIC")) {
            submit("The cat sits", type, "1").andExpect(status().isOk())
                    .andExpect(content().string(containsString("12.3%")))
                    .andExpect(content().string(containsString("data-tree=")));
        }
    }

    @Test
    void escapesTheWordsOfTheUser() throws Exception {
        userTyped("<img/src=x/onerror=alert(1)>", "<script>");

        for (String type : List.of("TEMPLATE", "DYNAMIC")) {
            submit("anything", type, "8").andExpect(status().isOk())
                    .andExpect(content().string(not(containsString("<img/src=x"))))
                    .andExpect(content().string(not(containsString("<script></"))))
                    .andExpect(content().string(containsString("&lt;script&gt;")));
        }
    }

    @Test
    void keepsTheSentenceWhenToxicityIsUnavailable() throws Exception {
        when(languageClient.analyzeToxicity(anyString(), any())).thenReturn(OptionalDouble.empty());

        submit("The cat sits", "TEMPLATE", "1").andExpect(status().isOk())
                .andExpect(content().string(containsString("Captain ")))
                .andExpect(content().string(containsString("Not available")));
    }

    @Test
    void rejectsBadInputWithoutCallingGoogle() throws Exception {
        org.mockito.Mockito.reset(languageClient);
        assertRejected(submit("  ", "DYNAMIC", ""), "Please enter some text");
        assertRejected(submit("a".repeat(151), "DYNAMIC", ""), "at most 150");
        assertRejected(submit("The cat sits", "OTHER", ""), "valid generation type");
        assertRejected(submit("The cat sits", "TEMPLATE", "99"), "valid template");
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
    void worksWithoutAKey() throws Exception {
        when(languageClient.isConfigured()).thenReturn(false);

        for (String type : List.of("TEMPLATE", "DYNAMIC")) {
            submit("The angry cat sleeps on the roof", type, "1").andExpect(status().isOk())
                    .andExpect(content().string(containsString("Needs a Google API key")))
                    .andExpect(content().string(containsString("built-in tagger")))
                    .andExpect(content().string(containsString("data-tree=")));
        }
        verify(languageClient, never()).analyzeSyntax(anyString(), any());
        verify(languageClient, never()).analyzeToxicity(anyString(), any());
    }

    @Test
    void fallsBackToTheTaggerWhenGoogleFails() throws Exception {
        when(languageClient.analyzeSyntax(anyString(), any()))
                .thenThrow(new ServiceUnavailableException("secret detail", null));

        submit("The cat sleeps on the roof", "TEMPLATE", "1").andExpect(status().isOk())
                .andExpect(content().string(containsString("Google could not analyze this")))
                .andExpect(content().string(not(containsString("secret detail"))));
        verify(languageClient, never()).analyzeToxicity(anyString(), any());
    }

    @Test
    void speaksItalian() throws Exception {
        when(languageClient.isConfigured()).thenReturn(false);

        mvc.perform(get("/").param("lang", "it")).andExpect(status().isOk())
                .andExpect(cookie().value("lang", "it"))
                .andExpect(content().string(containsString("La tua frase")))
                .andExpect(content().string(containsString("Capitan [nome] ordina")));
        mvc.perform(post("/").locale(Locale.ITALIAN).param("text", "Il gatto dorme sul tetto")
                        .param("generationType", "TEMPLATE").param("template", "1").param("theme", "OFFICE"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Come da mia ultima email, ")))
                .andExpect(content().string(containsString("Riprova")));
        assertRejected(mvc.perform(post("/").locale(Locale.ITALIAN)), "tipo di generazione valido");
    }

    @Test
    void bothLanguagesHaveTheSameTexts() throws Exception {
        var english = PropertiesLoaderUtils.loadAllProperties("messages.properties");
        var italian = PropertiesLoaderUtils.loadAllProperties("messages_it.properties");
        assertThat(italian.keySet()).isEqualTo(english.keySet());
    }

    @Test
    void doesNotServeTheDatasets() throws Exception {
        mvc.perform(get("/dataset/en/space/nouns.txt")).andExpect(status().isNotFound());
    }
}
