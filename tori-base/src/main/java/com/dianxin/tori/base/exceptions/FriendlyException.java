package com.dianxin.tori.base.exceptions;

import org.jspecify.annotations.NonNull;

/**
 * Unchecked exception intended to surface user-caused or validation errors directly to
 * end users (such as invalid input, incorrect credentials, or failed validation).
 *
 * @see InternalException
 */
@SuppressWarnings("unused")
public class FriendlyException extends RuntimeException {
    /**
     * Constructs a new {@code FriendlyException} with a default message.
     */
    public FriendlyException() {
        this("Unknown Exception Message.");
    }

    /**
     * Constructs a new {@code FriendlyException} with the specified user-facing message.
     *
     * @param message the user-facing error message
     */
    public FriendlyException(@NonNull String message) {
        super(message);
    }

    /**
     * Constructs a new {@code FriendlyException} with the specified message and cause.
     *
     * @param message the user-facing error message
     * @param cause   the underlying cause of the exception
     */
    public FriendlyException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs a new {@code FriendlyException} with the specified cause.
     *
     * @param cause the underlying cause of the exception
     */
    public FriendlyException(Throwable cause) {
        super(cause);
    }
}