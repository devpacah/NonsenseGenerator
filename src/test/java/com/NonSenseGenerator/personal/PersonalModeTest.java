package com.NonSenseGenerator.personal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;

import java.net.InetAddress;
import java.net.ServerSocket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = "app.personal=true")
@AutoConfigureMockMvc
class PersonalModeTest {

    @Autowired
    private MockMvc mvc;
    @LocalServerPort
    private int port;
    @MockitoSpyBean
    private OpenPages openPages;

    @Test
    void quitStopsTheApplicationButOtherWebsitesCannotUseIt() throws Exception {
        doNothing().when(openPages).stop();
        mvc.perform(get("/")).andExpect(content().string(containsString("id=\"quit\"")));
        mvc.perform(post("/app/quit")).andExpect(status().is4xxClientError());
        verify(openPages, never()).stop();

        mvc.perform(post("/app/quit").header("X-Nonsense-Generator", "quit")).andExpect(status().isNoContent());
        verify(openPages).stop();
    }

    @Test
    void recognizesItselfAndOtherPrograms() throws Exception {
        assertThat(PersonalStartup.isRunningAt(port)).isTrue();
        try (ServerSocket other = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))) {
            assertThat(PersonalStartup.isBusy(other.getLocalPort())).isTrue();
            assertThat(PersonalStartup.isRunningAt(other.getLocalPort())).isFalse();
        }
    }
}
