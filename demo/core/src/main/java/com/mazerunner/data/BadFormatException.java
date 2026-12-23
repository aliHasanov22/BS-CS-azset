package com.mazerunner.data;

/**
 * Exception thrown when a map file, save file, or achievements file
 * contains invalid data or breaks a validation rule.
 *
 * @author Maryamkhanim Babayeva
 */
public class BadFormatException extends RuntimeException {

    /**
     * Creates a format exception with an error message.
     *
     * @param message explanation of what went wrong
     */
    public BadFormatException(String message) {
        super(message);
    }

    /**
     * Creates a format exception with an error message and cause.
     *
     * @param message explanation of what went wrong
     * @param cause   original exception that caused the failure
     */
    public BadFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}
