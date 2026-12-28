package com.NonSenseGenerator.controller;

import com.NonSenseGenerator.service.UserInputException;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;

import java.util.Locale;

/** Shows an exception as a message in the language of the visitor. */
@Component
class ErrorMessages {

    private static final Logger logger = LoggerFactory.getLogger(ErrorMessages.class);

    private final MessageSource messages;

    ErrorMessages(MessageSource messages) {
        this.messages = messages;
    }

    void show(RuntimeException exception, Model model, HttpServletResponse response, Locale locale) {
        if (exception instanceof UserInputException input) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            model.addAttribute("errorMessage", messages.getMessage(input.getMessage(), input.getArguments(), locale));
        } else {
            logger.error("Unexpected error", exception);
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            model.addAttribute("errorMessage", messages.getMessage("error.unexpected", null, locale));
        }
    }

    static <E extends Enum<E>> E parse(Class<E> type, String value, String errorCode) {
        try {
            return Enum.valueOf(type, value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new UserInputException(errorCode);
        }
    }

    static int parseNumber(String value, String errorCode) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new UserInputException(errorCode);
        }
    }
}
