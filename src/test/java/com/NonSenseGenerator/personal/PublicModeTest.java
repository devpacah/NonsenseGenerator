package com.NonSenseGenerator.personal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PublicModeTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void visitorsCannotStopTheServer() throws Exception {
        mvc.perform(get("/")).andExpect(content().string(not(containsString("id=\"quit\""))));
        mvc.perform(post("/app/quit").header("X-Nonsense-Generator", "quit")).andExpect(status().isNotFound());
        mvc.perform(get("/app/session")).andExpect(status().isNotFound());
    }
}
