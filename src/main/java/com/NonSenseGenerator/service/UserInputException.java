package com.NonSenseGenerator.service;

/** The user can fix this by changing the input. The message is shown on the page. */
public class UserInputException extends RuntimeException {
    public UserInputException(String message) {
        super(message);
    }
}
