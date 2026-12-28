package com.NonSenseGenerator.personal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Tells the pages whether to show the Quit button. */
@ControllerAdvice
class PersonalModel {

    private final boolean personal;

    PersonalModel(@Value("${app.personal}") boolean personal) {
        this.personal = personal;
    }

    @ModelAttribute("personal")
    boolean personal() {
        return personal;
    }
}
