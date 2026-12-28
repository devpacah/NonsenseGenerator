package com.NonSenseGenerator.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Locale;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class GameControllerTest {

    private static final String TEXT = "The dog sleeps on the mat.";

    @Autowired
    private MockMvc mvc;

    @Test
    void playsFromStartToEnd() throws Exception {
        mvc.perform(get("/game")).andExpect(status().isOk()).andExpect(content().string(containsString("Your text")));
        mvc.perform(post("/game/play").param("text", TEXT).param("blanks", "15")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Noun")))
                .andExpect(content().string(containsString("singular")));
        mvc.perform(post("/game/result").param("text", TEXT).param("token", "1").param("answer", "king, the <b>old</b> one"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<b>king, the &lt;b&gt;old&lt;/b&gt; one</b>")))
                .andExpect(content().string(containsString("data-tree=")));
    }

    @Test
    void offersStoriesInBothLanguages() throws Exception {
        mvc.perform(post("/game/play").param("story", "true")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Give me these words")));
        mvc.perform(post("/game/play").locale(Locale.ITALIAN).param("story", "true")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Dammi queste parole")));
    }

    @Test
    void keepsTheAnswersWhenOneIsMissing() throws Exception {
        mvc.perform(post("/game/result").param("text", TEXT)
                        .param("token", "1", "5").param("answer", "elephant", ""))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Please fill in every word")))
                .andExpect(content().string(containsString("value=\"elephant\"")));
    }

    @Test
    void survivesBadRequests() throws Exception {
        mvc.perform(post("/game/result")).andExpect(status().isBadRequest());
        mvc.perform(post("/game/result").param("text", TEXT).param("token", "x").param("answer", "y"))
                .andExpect(status().isBadRequest()).andExpect(content().string(not(containsString("Exception"))));
        mvc.perform(post("/game/play").param("text", " ")).andExpect(status().isBadRequest());
        mvc.perform(get("/game/result")).andExpect(redirectedUrl("/game"));
    }
}
