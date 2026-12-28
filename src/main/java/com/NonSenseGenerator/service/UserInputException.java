package com.NonSenseGenerator.service;

/** The user can fix this by changing the input. The message is a code from messages.properties. */
public class UserInputException extends RuntimeException {

    private final transient Object[] arguments;

    public UserInputException(String messageCode, Object... arguments) {
        super(messageCode);
        this.arguments = arguments;
    }

    public Object[] getArguments() {
        return arguments;
    }
}
