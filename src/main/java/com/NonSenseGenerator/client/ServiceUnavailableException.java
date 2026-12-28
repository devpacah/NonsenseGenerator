package com.NonSenseGenerator.client;

/** A required external service failed. The message is shown on the page, so keep details in the cause. */
public class ServiceUnavailableException extends RuntimeException {
    public ServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
