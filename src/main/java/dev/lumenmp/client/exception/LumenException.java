package dev.lumenmp.client.exception;

public class LumenException extends RuntimeException {

    public LumenException(final String message) {
        super(message);
    }

    public LumenException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
