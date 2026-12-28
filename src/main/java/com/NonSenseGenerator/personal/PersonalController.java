package com.NonSenseGenerator.personal;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/** What session.js talks to. It does not exist on a public server. */
@RestController
@RequestMapping("/app")
@ConditionalOnProperty("app.personal")
class PersonalController {

    private final OpenPages openPages;

    PersonalController(OpenPages openPages) {
        this.openPages = openPages;
    }

    @GetMapping("/name")
    String name() {
        return PersonalStartup.NAME;
    }

    @GetMapping("/session")
    SseEmitter session() {
        return openPages.connect();
    }

    // Other websites cannot send this header, so they cannot stop the application
    @PostMapping(path = "/quit", headers = "X-Nonsense-Generator")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void quit() {
        openPages.stop();
    }
}
