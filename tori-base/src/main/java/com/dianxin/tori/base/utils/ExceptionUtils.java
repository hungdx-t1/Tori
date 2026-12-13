package com.dianxin.tori.base.utils;

import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;

/**
 * Utility methods for inspecting and unwrapping {@link Throwable} instances.
 */
@SuppressWarnings("unused")
public final class ExceptionUtils {
    private ExceptionUtils() {}

    /**
     * Unwraps nested {@link CompletionException} and {@link ExecutionException} wrappers
     * while a non-null cause is present.
     *
     * <p>Stops early if a wrapper has a {@code null} cause or if the current throwable is
     * no longer a {@link CompletionException} or {@link ExecutionException}.
     *
     * @param throwable the throwable to unwrap
     * @return the innermost unwrapped cause, or the original throwable if not wrapped
     */
    public static Throwable unwrap(@NonNull Throwable throwable) {
        Throwable current = throwable;
        while (current.getCause() != null && (current instanceof CompletionException || current instanceof ExecutionException)) {
            current = current.getCause();
        }
        return current;
    }
}