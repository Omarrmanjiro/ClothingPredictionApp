package com.emsi.clothing_prediction_app.utils;

/**
 * Generic sealed-like result wrapper used across the domain and data layers.
 *
 * <p>Usage:
 * <pre>
 *   Result&lt;Prediction&gt; r = Result.success(prediction);
 *   if (r instanceof Result.Success) { ... }
 * </pre>
 *
 * @param <T> The type of the successful payload.
 */
public abstract class Result<T> {

    private Result() { /* sealed */ }

    // ── Factory methods ───────────────────────────────────────────────────────

    /** Creates a successful result wrapping {@code data}. */
    public static <T> Result<T> success(T data) {
        return new Success<>(data);
    }

    /**
     * Creates an error result.
     *
     * @param message   Human-readable error description shown to the user.
     * @param throwable The underlying exception (may be {@code null}).
     */
    public static <T> Result<T> error(String message, Throwable throwable) {
        return new Error<>(message, throwable);
    }

    // ── Subtypes ──────────────────────────────────────────────────────────────

    /** Represents a successful outcome. */
    public static final class Success<T> extends Result<T> {
        /** The returned payload. */
        public final T data;

        public Success(T data) {
            this.data = data;
        }
    }

    /** Represents a failure. */
    public static final class Error<T> extends Result<T> {
        /** Human-readable description of the error. */
        public final String message;
        /** The underlying cause, may be {@code null}. */
        public final Throwable throwable;

        public Error(String message, Throwable throwable) {
            this.message = message;
            this.throwable = throwable;
        }

        /** Convenience constructor when there is no throwable to attach. */
        public Error(String message) {
            this(message, null);
        }
    }
}
