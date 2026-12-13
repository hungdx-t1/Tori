package com.dianxin.tori.base.exceptions;

/**
 * Unchecked exception representing an unexpected internal or system failure.
 *
 * <p>Intended for system, infrastructure, or programming errors rather than user-facing
 * input or validation mistakes.
 *
 * @see FriendlyException
 */
@SuppressWarnings("unused")
public class InternalException extends RuntimeException {
    /**
     * Constructs a new {@code InternalException} with a default message.
     */
    public InternalException() {
        this("Unknown Exception Message.");
    }

    /**
     * Constructs a new {@code InternalException} with the specified detail message.
     *
     * @param message the detail message describing the internal error
     */
    public InternalException(String message) {
        super(message);
    }

    /**
     * Constructs a new {@code InternalException} with the specified detail message and cause.
     *
     * @param message the detail message describing the internal error
     * @param cause   the underlying cause of the exception
     */
    public InternalException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs a new {@code InternalException} with the specified cause.
     *
     * @param cause the underlying cause of the exception
     */
    public InternalException(Throwable cause) {
        super(cause);
    }
}